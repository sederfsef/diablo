'use strict'
const { test } = require('node:test')
const assert = require('node:assert/strict')
const { once } = require('node:events')
const { spawn } = require('node:child_process')
const path = require('node:path')
const mc = require('minecraft-protocol')
const data = require('minecraft-data')('1.21.11')
async function until (predicate) {
  const end = Date.now() + 7000
  while (!predicate()) {
    if (Date.now() > end) throw new Error('Condition timeout')
    await new Promise(resolve => setTimeout(resolve, 10))
  }
}
test('integrated helper survives loss of its parent pipe and primary socket', { timeout: 15000 }, async t => {
  const server = mc.createServer({ host: '127.0.0.1', port: 0, version: '1.21.11',
    'online-mode': false, keepAlive: false, hideErrors: true })
  await once(server, 'listening')
  const helper = spawn(process.execPath, [path.join(__dirname, 'integrated.js')], { stdio: ['pipe', 'pipe', 'pipe'] })
  const clients = []
  t.after(async () => {
    clients.forEach(client => client.socket?.destroy())
    helper.kill()
    Object.values(server.clients).forEach(client => client.socket.destroy())
    await new Promise(resolve => server.socketServer.close(resolve))
  })
  let text = ''
  helper.stdout.on('data', chunk => { text += chunk })
  helper.stdin.end(JSON.stringify({ host: '127.0.0.1', port: server.socketServer.address().port,
    username: 'SessionTest', auth: 'session', session: { username: 'SessionTest',
      uuid: '03e2a99c-0fc0-3c38-ae7e-cb94855382c5', accessToken: '0', online: false } }) + '\n')
  let logins = 0
  let ended = false
  const movements = []
  server.on('playerJoin', client => {
    logins++
    client.on('end', () => { ended = true })
    client.on('position', packet => movements.push(packet.x))
    client.write('login', data.loginPacket)
    client.write('position', { x: 1, y: 80, z: 1, yaw: 0, pitch: 0, dx: 0, dy: 0, dz: 0, flags: {}, teleportId: 7 })
  })
  await until(() => /READY (\d+) (\d+)/.test(text))
  const [, primaryPort, standbyPort] = /READY (\d+) (\d+)/.exec(text)
  function connect (port) {
    const client = mc.createClient({ host: '127.0.0.1', port: Number(port), version: '1.21.11', auth: 'offline', username: 'SessionTest', hideErrors: true })
    client.positions = 0
    client.messages = 0
    client.on('position', packet => { client.positions++; client.write('teleport_confirm', { teleportId: packet.teleportId }) })
    client.on('system_chat', () => { client.messages++ })
    clients.push(client)
    return client
  }
  const primary = connect(primaryPort)
  const standby = connect(standbyPort)
  await until(() => primary.positions && standby.positions)
  helper.stdout.destroy() // The JVM's output pipe disappears when Diadlo exits.
  primary.socket.destroy()
  await until(() => standby.messages > 0)
  standby.write('position', { x: 4, y: 80, z: 1, flags: {} })
  await until(() => movements.includes(4))
  assert.equal(logins, 1)
  assert.equal(ended, false)
  assert.equal(helper.exitCode, null)
})
