'use strict'
const { test } = require('node:test')
const assert = require('node:assert/strict')
const { once } = require('node:events')
const mc = require('minecraft-protocol')
const data = require('minecraft-data')('1.21.11')
const { SessionProxy } = require('./proxy')
async function until (predicate) {
  const end = Date.now() + 7000
  while (!predicate()) {
    if (Date.now() > end) throw new Error('Condition timeout')
    await new Promise(resolve => setTimeout(resolve, 10))
  }
}
function position (id, x) { return { teleportId: id, x, y: 80, z: 1, yaw: 0, pitch: 0, dx: 0, dy: 0, dz: 0, flags: {} } }
async function fixture (t, extra = false) {
  const servers = []
  for (let i = 0; i < (extra ? 2 : 1); i++) {
    const server = mc.createServer({ host: '127.0.0.1', port: 0, version: '1.21.11',
      'online-mode': false, keepAlive: false, hideErrors: true })
    await once(server, 'listening')
    servers.push(server)
  }
  const proxy = new SessionProxy({ host: '127.0.0.1', port: servers[0].socketServer.address().port,
    username: 'WorldTest', auth: 'offline', primaryPort: 0, standbyPort: 0 })
  const failures = []
  proxy.on('failure', error => failures.push(error.message))
  const clients = []
  t.after(async () => {
    clients.forEach(client => client.socket?.destroy())
    await proxy.close()
    for (const server of servers) {
      Object.values(server.clients).forEach(client => client.socket.destroy())
      await new Promise(resolve => server.socketServer.close(resolve))
    }
  })
  await proxy.listen()
  for (const port of [proxy.options.primaryPort, proxy.options.standbyPort]) {
    const client = mc.createClient({ host: '127.0.0.1', port, version: '1.21.11', username: 'WorldTest', auth: 'offline', hideErrors: true })
    client.positions = []
    client.configurations = 0
    client.endedFixture = false
    client.on('position', packet => { client.positions.push(packet.teleportId); client.write('teleport_confirm', { teleportId: packet.teleportId }) })
    client.on('start_configuration', () => { client.configurations++ })
    client.on('end', () => { client.endedFixture = true })
    client.on('error', error => failures.push(error.message))
    clients.push(client)
  }
  return { servers, proxy, clients, failures }
}

test('configuration restart and respawn preserve both windows and allow handoff', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  let upstream
  let logins = 0
  const moves = []
  f.servers[0].on('playerJoin', client => {
    upstream = client; logins++
    client.on('position', packet => moves.push(packet.x))
    client.write('login', data.loginPacket)
    client.write('position', position(7, 1))
  })
  await until(() => f.clients.every(c => c.positions.includes(7)))
  const firstSocket = f.proxy.upstream
  upstream.once('configuration_acknowledged', () => {
    upstream.state = mc.states.CONFIGURATION
    upstream.once('finish_configuration', () => {
      upstream.state = mc.states.PLAY
      upstream.write('login', { ...data.loginPacket, entityId: 2 })
      upstream.write('position', position(8, 10))
    })
    upstream.write('select_known_packs', { packs: [] })
    for (const registry of Object.values(data.loginPacket.dimensionCodec)) upstream.write('registry_data', registry)
    upstream.write('finish_configuration', {})
  })
  upstream.write('start_configuration', {})
  await until(() => f.clients.every(c => c.positions.includes(8)))
  assert.equal(f.proxy.upstream, firstSocket)
  assert.equal(logins, 1)
  assert.ok(f.clients.every(c => c.configurations === 1 && !c.endedFixture))
  upstream.write('respawn', { worldState: data.loginPacket.worldState, copyMetadata: 3 })
  upstream.write('position', position(9, 20))
  await until(() => f.clients.every(c => c.positions.includes(9)))
  f.clients[0].socket.destroy()
  await until(() => f.proxy.active === 'standby' && !f.proxy.pendingTeleport)
  f.clients[1].write('position', { x: 21, y: 80, z: 1, flags: {} })
  await until(() => moves.includes(21))
  assert.equal(f.proxy.stopped, false)
  assert.deepEqual(f.failures, [])
})

test('server-directed transfer uses transfer intent, carries opaque cookies and keeps local windows', { timeout: 15000 }, async t => {
  const f = await fixture(t, true)
  let first
  let second
  const intents = []
  const cookieReplies = []
  const moves = []
  f.servers[0].on('playerJoin', client => {
    first = client
    client.write('login', data.loginPacket)
    client.write('position', position(7, 1))
  })
  f.servers[1].on('connection', client => {
    // The test server library predates transfer intent. Record the real wire
    // value, then let its existing login implementation serve this fixture.
    client.prependListener('set_protocol', packet => {
      intents.push(packet.nextState)
      if (packet.nextState === 3) packet.nextState = 2
    })
    client.on('cookie_response', packet => cookieReplies.push(packet))
  })
  f.servers[1].on('playerJoin', client => {
    second = client
    client.on('position', packet => moves.push(packet.x))
    client.write('login', { ...data.loginPacket, entityId: 3 })
    client.write('cookie_request', { cookie: 'fixture:route' })
    client.write('position', position(8, 30))
  })
  await until(() => f.clients.every(c => c.positions.includes(7)))
  first.write('store_cookie', { key: 'fixture:route', value: Buffer.from('opaque-fixture') })
  first.write('transfer', { host: '127.0.0.1', port: f.servers[1].socketServer.address().port })
  await until(() => f.clients.every(c => c.positions.includes(8)))
  assert.ok(second)
  assert.deepEqual(intents, [3])
  await until(() => cookieReplies.length > 0)
  assert.equal(cookieReplies[0].value.toString(), 'opaque-fixture')
  assert.ok(f.clients.every(c => !c.endedFixture && c.configurations === 1))
  f.clients[0].write('position', { x: 31, y: 80, z: 1, flags: {} })
  await until(() => moves.includes(31))
  assert.deepEqual(f.failures, [])
})
