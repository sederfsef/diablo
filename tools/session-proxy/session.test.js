'use strict'
const { test } = require('node:test')
const assert = require('node:assert/strict')
const { once } = require('node:events')
const mc = require('minecraft-protocol')
const nbt = require('prismarine-nbt')
const data = require('minecraft-data')('1.21.11')
const { SessionProxy, VERSION } = require('./proxy')

async function until (predicate) {
  const deadline = Date.now() + 7000
  while (!predicate()) {
    if (Date.now() > deadline) throw new Error('Condition timeout')
    await new Promise(resolve => setTimeout(resolve, 10))
  }
}

for (const auth of ['offline', 'session']) test(`${auth}: one upstream survives primary TCP loss; standby controls same session`, { timeout: 20000 }, async t => {
  const backend = mc.createServer({ host: '127.0.0.1', port: 0, version: VERSION,
    'online-mode': false, keepAlive: false, hideErrors: true, registryCodec: data.loginPacket.dimensionCodec })
  await once(backend, 'listening')
  const failures = []
  backend.on('error', error => failures.push(error))
  const proxy = new SessionProxy({ host: '127.0.0.1', port: backend.socketServer.address().port,
    username: 'SessionTest', auth, session: { username: 'SessionTest', uuid: '03e2a99c-0fc0-3c38-ae7e-cb94855382c5', accessToken: '0', online: false }, primaryPort: 0, standbyPort: 0 })
  proxy.on('failure', error => failures.push(error))
  let logins = 0
  let upstream
  const received = []
  let upstreamEnded = false
  backend.on('playerJoin', client => {
    logins++
    upstream = client
    client.on('error', error => failures.push(error))
    client.on('end', () => { upstreamEnded = true })
    client.on('packet', (params, meta) => received.push({ name: meta.name, params }))
    client.write('login', data.loginPacket)
    client.write('position', { x: 10, y: 80, z: 20, dx: 0, dy: 0, dz: 0, yaw: 40, pitch: 0, flags: {}, teleportId: 7 })
  })
  await proxy.listen()
  const clients = []
  t.after(async () => {
    for (const client of clients) client.socket?.destroy()
    await proxy.close()
    for (const client of Object.values(backend.clients)) client.socket.destroy()
    await new Promise(resolve => backend.socketServer.close(resolve))
  })
  const makeClient = port => {
    const client = mc.createClient({ host: '127.0.0.1', port, version: VERSION, auth: 'offline', username: 'SessionTest', hideErrors: true })
    client.on('error', error => failures.push(error))
    client.positions = []
    client.messages = []
    client.slots = []
    client.registries = 0
    client.on('registry_data', () => client.registries++)
    client.on('position', packet => { client.positions.push(packet); client.write('teleport_confirm', { teleportId: packet.teleportId }) })
    client.on('system_chat', packet => client.messages.push(packet))
    client.on('held_item_slot', packet => client.slots.push(packet.slot))
    clients.push(client)
    return client
  }
  const primary = makeClient(proxy.options.primaryPort)
  await until(() => proxy.peers.size === 1)
  assert.equal(logins, 0, 'backend waits for both windows')
  const standby = makeClient(proxy.options.standbyPort)
  await until(() => primary.positions.length && standby.positions.length)
  assert.equal(logins, 1)
  assert.ok(primary.registries > 0 && primary.registries === standby.registries)
  assert.equal(primary.uuid, standby.uuid)
  assert.equal(primary.uuid, proxy.upstream.uuid)
  await until(() => received.some(p => p.name === 'teleport_confirm'))
  assert.equal(received.filter(p => p.name === 'teleport_confirm').length, 1, 'deduplicate server teleport confirmations')
  primary.write('chat_command', { command: 'diadlo-proxy handoff' })
  await until(() => proxy.active === 'standby' && !proxy.pendingTeleport)
  standby.write('chat_command', { command: 'diadlo-proxy handoff' })
  await until(() => proxy.active === 'primary' && !proxy.pendingTeleport)
  assert.ok(!received.some(p => p.name === 'chat_command'), 'local control commands never reach server')
  primary.write('held_item_slot', { slotId: 3 })
  await until(() => standby.slots.includes(3))
  standby.write('position', { x: 999, y: 80, z: 20, flags: {} })
  primary.write('position', { x: 12, y: 80, z: 20, flags: {} })
  await until(() => received.some(p => p.name === 'position' && p.params.x === 12))
  assert.ok(!received.some(p => p.name === 'position' && p.params.x === 999), 'standby input is ignored')
  primary.socket.destroy() // abrupt loss, not an orderly Minecraft logout
  await until(() => proxy.active === 'standby' && !proxy.pendingTeleport)
  standby.write('position', { x: 13, y: 80, z: 20, flags: {} })
  await until(() => received.some(p => p.name === 'position' && p.params.x === 13))
  assert.equal(logins, 1, 'no second server login')
  assert.equal(upstreamEnded, false)
  const before = received.filter(p => p.name === 'keep_alive').length
  upstream.write('keep_alive', { keepAliveId: 12345n })
  await until(() => received.filter(p => p.name === 'keep_alive').length > before)
  upstream.write('system_chat', { content: nbt.comp({ text: nbt.string('after handoff') }), isActionBar: false })
  await until(() => standby.messages.some(p => p.content.value.text.value === 'after handoff'))
  assert.equal(failures.length, 0, failures.map(e => e.message).join('; '))
  // A backend kick closes both sides; no hidden automatic re-login is performed.
  upstream.end('fixture shutdown')
  await until(() => proxy.stopped)
})

test('offline upstream is restricted to loopback fixtures', () => {
  assert.throws(() => new SessionProxy({ host: 'example.com', username: 'test', auth: 'offline' }), /local test/)
})
