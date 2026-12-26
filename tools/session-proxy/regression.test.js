'use strict'
const { test } = require('node:test')
const assert = require('node:assert/strict')
const { once } = require('node:events')
const { spawn, execFileSync } = require('node:child_process')
const path = require('node:path')
const fs = require('node:fs')
const mc = require('./node_modules/minecraft-protocol')
const data = require('./node_modules/minecraft-data')('1.21.11')
const { SessionProxy } = require('./proxy')
const runtime = __dirname
const javaBin = 'C:\\Program Files\\Eclipse Adoptium\\jdk-25.0.2.10-hotspot\\bin'
const delay = ms => new Promise(resolve => setTimeout(resolve, ms))
async function until (predicate) {
  const deadline = Date.now() + 8000
  while (!predicate()) {
    if (Date.now() > deadline) throw new Error('Condition timeout')
    await delay(5)
  }
}
const pose = (teleportId, x = 1) => ({ teleportId, x, y: 80, z: 1, dx: 0, dy: 0, dz: 0, yaw: 0, pitch: 0, flags: {} })

async function fixture (t, options = {}) {
  const failures = []
  const server = mc.createServer({ host: '127.0.0.1', port: 0, version: '1.21.11',
    'online-mode': false, keepAlive: false, hideErrors: true })
  await once(server, 'listening')
  let remote, logins = 0
  const received = []
  server.on('playerJoin', client => {
    remote = client; logins++
    client.on('packet', (params, meta, raw) => received.push({ params, name: meta.name, raw: Buffer.from(raw) }))
    client.on('error', e => failures.push(e.message))
    client.write('login', data.loginPacket)
    client.write('position', pose(7))
  })
  const config = { host: '127.0.0.1', port: server.socketServer.address().port,
    username: 'RepairFixture', auth: 'offline', primaryPort: 0, standbyPort: 0 }
  const clients = []
  let proxy, owner, servicePid, ports
  if (options.javaOwner) {
    execFileSync(path.join(javaBin, 'javac.exe'), ['--release', '21', '-encoding', 'UTF-8', '-d', __dirname, path.join(__dirname, 'OwnerProbe.java')], { windowsHide: true })
    owner = spawn(options.ownerJava || path.join(javaBin, 'java.exe'), ['-cp', __dirname, 'OwnerProbe', path.join(runtime, 'node.exe'), path.join(runtime, 'integrated.js'), runtime], { windowsHide: true })
    let output = ''
    owner.stdout.on('data', chunk => { output += chunk })
    owner.stdin.write(JSON.stringify(config) + '\n')
    await until(() => /READY (\d+) (\d+)/.test(output))
    ports = /READY (\d+) (\d+)/.exec(output).slice(1).map(Number)
    servicePid = Number(/SERVICE_PID (\d+)/.exec(output)[1])
  } else {
    proxy = new SessionProxy(config)
    proxy.on('failure', e => failures.push(e.message))
    await proxy.listen()
    ports = [proxy.options.primaryPort, proxy.options.standbyPort]
  }
  t.after(async () => {
    for (const client of clients) client.socket?.destroy()
    if (proxy) await proxy.close()
    owner?.kill()
    if (servicePid) { try { process.kill(servicePid) } catch {} }
    Object.values(server.clients).forEach(client => client.socket.destroy())
    await new Promise(resolve => server.socketServer.close(resolve))
  })
  for (const [index, port] of ports.entries()) {
    const client = mc.createClient({ host: '127.0.0.1', port, version: '1.21.11', username: 'RepairFixture', auth: 'offline', hideErrors: true })
    client.positions = []; client.sounds = []; client.kicks = []; client.messages = 0; client.endedFixture = false
    client.delayed = new Set()
    client.on('error', e => failures.push(e.message))
    client.on('end', () => { client.endedFixture = true; client.delayed.forEach(clearTimeout) })
    client.on('position', p => {
      client.positions.push(p.teleportId)
      const wait = options.ackDelay ? options.ackDelay(index, p.teleportId) : 0
      if (wait) {
        const timer = setTimeout(() => { client.delayed.delete(timer); if (!client.endedFixture) client.write('teleport_confirm', { teleportId: p.teleportId }) }, wait)
        client.delayed.add(timer)
      } else client.write('teleport_confirm', { teleportId: p.teleportId })
    })
    client.on('packet', (_, m, raw) => { if (m.name === 'sound_effect') client.sounds.push(Buffer.from(raw)) })
    client.on('kick_disconnect', p => client.kicks.push(p.reason))
    client.on('system_chat', () => { client.messages++ })
    clients.push(client)
  }
  await until(() => clients.every(c => c.positions.includes(7)))
  return { server, proxy, owner, clients, failures, received, get remote () { return remote }, get logins () { return logins } }
}

test('inline sound holders round-trip without uninitialized discriminator bytes', () => {
  const serializer = mc.createSerializer({ state: 'play', isServer: true, version: '1.21.11' })
  const parser = mc.createDeserializer({ state: 'play', isServer: false, version: '1.21.11' })
  for (let i = 0; i < 250; i++) {
    const sound = i % 2 ? { soundId: i } : { data: { soundName: 'minecraft:entity.player.levelup', fixedRange: i % 3 ? 0 : undefined } }
    const packet = { name: 'sound_effect', params: { sound, soundCategory: 'player', x: -123, y: 640, z: i, volume: 1, pitch: 1, seed: -42n } }
    const bytes = serializer.createPacketBuffer(packet)
    assert.deepEqual(serializer.createPacketBuffer(parser.parsePacketBuffer(bytes).data), bytes)
  }
})

test('ordinary server packets reach both windows byte-for-byte, including inline sounds', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  const serializer = mc.createSerializer({ state: 'play', isServer: true, version: '1.21.11' })
  const bytes = []
  for (let i = 0; i < 200; i++) {
    const sound = i % 2 ? { soundId: i } : { data: { soundName: 'minecraft:entity.player.levelup', fixedRange: 0 } }
    const raw = serializer.createPacketBuffer({ name: 'sound_effect', params: { sound, soundCategory: 'player', x: i, y: 640, z: 0, volume: 1, pitch: 1, seed: BigInt(i) } })
    bytes.push(raw); f.remote.writeRaw(raw)
  }
  await until(() => f.clients.every(c => c.sounds.length === bytes.length))
  for (const client of f.clients) client.sounds.forEach((b, i) => assert.deepEqual(b, bytes[i]))
  assert.deepEqual(f.failures, [])
})

function equipmentPacket (count, rich) {
  const equipments = []
  for (let slot = 0; slot < count; slot++) {
    const components = rich ? [
      { type: 'custom_name', data: { type: 'compound', value: { text: { type: 'string', value: 'Fixture gear ' + slot + ' ' + 'x'.repeat(50) } } } },
      { type: 'lore', data: [{ type: 'compound', value: { text: { type: 'string', value: 'Fixture lore ' + 'y'.repeat(60) } } }] }
    ] : []
    equipments.push({ slot, item: { itemCount: 1, itemId: data.itemsByName.diamond_helmet.id,
      addedComponentCount: components.length, removedComponentCount: 0, components, removeComponents: [] } })
  }
  return { name: 'entity_equipment', params: { entityId: 42, equipments } }
}

test('equipment parsing preserves continuation bits and the original packet buffer', () => {
  const serializer = mc.createSerializer({ state: 'play', isServer: true, version: '1.21.11' })
  const parser = mc.createDeserializer({ state: 'play', isServer: false, version: '1.21.11' })
  for (const rich of [false, true]) for (let count = 1; count <= 7; count++) {
    const bytes = serializer.createPacketBuffer(equipmentPacket(count, rich))
    const original = Buffer.from(bytes)
    const parsed = parser.parsePacketBuffer(bytes)
    assert.equal(parsed.data.params.equipments.length, count)
    assert.deepEqual(bytes, original, 'decoder modified the wire input')
    assert.deepEqual(parsed.fullBuffer, original)
    assert.equal(parsed.metadata.size, original.length)
    assert.deepEqual(serializer.createPacketBuffer(parsed.data), original)
  }
})

test('complete equipment packets with NBT metadata survive compression, relay, and handoff', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  for (const c of f.clients) {
    c.equipmentPackets = []
    c.on('packet', (p, m, raw, full) => {
      if (m.name === 'entity_equipment') c.equipmentPackets.push({ data: p, raw: Buffer.from(full || raw) })
    })
  }
  const serializer = mc.createSerializer({ state: 'play', isServer: true, version: '1.21.11' })
  const expected = []
  for (let i = 0; i < 80; i++) {
    const count = 1 + (i % 7)
    const bytes = serializer.createPacketBuffer(equipmentPacket(count, true))
    expected.push({ bytes, count })
    f.remote.writeRaw(Buffer.from(bytes))
  }
  await until(() => f.clients.every(c => c.equipmentPackets.length === expected.length))
  for (const c of f.clients) c.equipmentPackets.forEach((p, i) => {
    assert.deepEqual(p.raw, expected[i].bytes)
    assert.equal(p.data.equipments.length, expected[i].count)
  })
  f.clients[0].socket.destroy()
  await until(() => f.proxy.active === 'standby' && !f.proxy.pendingTeleport)
  const bytes = serializer.createPacketBuffer(equipmentPacket(7, true))
  f.remote.writeRaw(bytes)
  await until(() => f.clients[1].equipmentPackets.length === expected.length + 1)
  assert.deepEqual(f.clients[1].equipmentPackets.at(-1).raw, bytes)
  assert.equal(f.clients[1].endedFixture, false)
  assert.deepEqual(f.failures, [])
})

test('standby teleport acknowledgement cannot advance the server ahead of the active window', { timeout: 15000 }, async t => {
  const f = await fixture(t, { ackDelay: (index, id) => index === 0 && id === 7 ? 200 : 0 })
  await delay(70)
  assert.equal(f.received.filter(p => p.name === 'teleport_confirm').length, 0)
  await until(() => f.received.some(p => p.name === 'teleport_confirm' && p.params.teleportId === 7))
  assert.equal(f.received.filter(p => p.name === 'teleport_confirm').length, 1)
})

test('closing active window with an unconfirmed server teleport still transfers control', { timeout: 15000 }, async t => {
  const f = await fixture(t, { ackDelay: (index, id) => index === 0 && id === 8 ? 2000 : 0 })
  f.remote.write('position', pose(8, 10))
  await until(() => f.clients.every(c => c.positions.includes(8)))
  f.clients[0].socket.destroy()
  await until(() => f.proxy.active === 'standby' && !f.proxy.pendingTeleport)
  await until(() => f.received.some(p => p.name === 'teleport_confirm' && p.params.teleportId === 8))
  f.clients[1].write('position', { x: 11, y: 80, z: 1, flags: {} })
  await until(() => f.received.some(p => p.name === 'position' && p.params.x === 11))
  assert.equal(f.logins, 1); assert.equal(f.clients[1].endedFixture, false)
  assert.deepEqual(f.failures, [])
})

test('twenty control transfers retain the single upstream connection', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  for (let i = 0; i < 20; i++) {
    assert.equal(f.proxy.handoff(), true)
    await until(() => !f.proxy.pendingTeleport)
    const active = f.proxy.active === 'primary' ? f.clients[0] : f.clients[1]
    active.write('position', { x: i + 2, y: 80, z: 1, flags: {} })
    await until(() => f.received.some(p => p.name === 'position' && p.params.x === i + 2))
  }
  assert.equal(f.logins, 1); assert.ok(f.clients.every(c => !c.endedFixture))
  assert.deepEqual(f.failures, [])
})

test('upstream keep-alives continue after the first window disconnects', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  f.clients[0].socket.destroy()
  await until(() => f.proxy.active === 'standby' && !f.proxy.pendingTeleport)
  for (let i = 0; i < 10; i++) {
    const id = BigInt(1000 + i)
    f.remote.write('keep_alive', { keepAliveId: id })
    await until(() => f.received.some(p => p.name === 'keep_alive' && String(p.params.keepAliveId) === String(id)))
    assert.equal(f.received.filter(p => p.name === 'keep_alive' && String(p.params.keepAliveId) === String(id)).length, 1)
  }
  assert.equal(f.logins, 1); assert.equal(f.clients[1].endedFixture, false)
  assert.deepEqual(f.failures, [])
})

async function reconfigure (remote, id) {
  remote.once('configuration_acknowledged', () => {
    remote.state = mc.states.CONFIGURATION
    remote.once('finish_configuration', () => {
      remote.state = mc.states.PLAY
      remote.write('login', data.loginPacket)
      remote.write('position', pose(id, id))
    })
    remote.write('select_known_packs', { packs: [] })
    for (const registry of Object.values(data.loginPacket.dimensionCodec)) remote.write('registry_data', registry)
    remote.write('finish_configuration', {})
  })
  remote.write('start_configuration', {})
}

test('reconfiguration still works with byte-preserving forwarding', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  await reconfigure(f.remote, 8)
  await until(() => f.clients.every(c => c.positions.includes(8)))
  assert.equal(f.logins, 1); assert.equal(f.proxy.stopped, false)
  assert.deepEqual(f.failures, [])
})

test('active Diadlo movement resumes after configuration without a new login or teleport', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  const completed = [0, 0]
  f.clients.forEach((client, i) => client.on('finish_configuration', () => { completed[i]++ }))
  f.remote.once('configuration_acknowledged', () => {
    f.remote.state = mc.states.CONFIGURATION
    f.remote.once('finish_configuration', () => { f.remote.state = mc.states.PLAY })
    f.remote.write('select_known_packs', { packs: [] })
    for (const registry of Object.values(data.loginPacket.dimensionCodec)) f.remote.write('registry_data', registry)
    f.remote.write('finish_configuration', {})
  })
  f.remote.write('start_configuration', {})
  await until(() => completed.every(n => n === 1) && f.clients.every(c => c.state === 'play'))
  f.clients[0].write('position', { x: 202, y: 80, z: 1, flags: {} })
  await until(() => f.received.some(p => p.name === 'position' && p.params.x === 202))
  assert.equal(f.proxy.reconfiguring, false)
  assert.equal(f.logins, 1)
  f.clients[1].write('player_loaded', {})
  await delay(20)
  f.clients[0].socket.destroy()
  await until(() => f.proxy.active === 'standby' && !f.proxy.pendingTeleport)
  f.clients[1].write('position', { x: 203, y: 80, z: 1, flags: {} })
  await until(() => f.received.some(p => p.name === 'position' && p.params.x === 203))
  assert.deepEqual(f.failures, [])
})

test('standby receives no synthetic teleport while its player is absent after configuration', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  let worldExists = true
  let invalidSynthetic = 0
  let completed = 0
  f.clients[1].on('start_configuration', () => { worldExists = false })
  f.clients[1].on('finish_configuration', () => { completed++ })
  f.clients[1].on('position', p => {
    if (p.teleportId === 8) worldExists = true
    else if (p.teleportId >= 1000000000 && !worldExists) invalidSynthetic++
  })
  f.remote.once('configuration_acknowledged', () => {
    f.remote.state = mc.states.CONFIGURATION
    f.remote.once('finish_configuration', () => { f.remote.state = mc.states.PLAY })
    f.remote.write('select_known_packs', { packs: [] })
    for (const registry of Object.values(data.loginPacket.dimensionCodec)) f.remote.write('registry_data', registry)
    f.remote.write('finish_configuration', {})
  })
  f.remote.write('start_configuration', {})
  await until(() => completed === 1 && f.clients[1].state === 'play')
  await delay(180)
  assert.equal(invalidSynthetic, 0, 'synthetic position reached a client with no player')
  f.remote.write('login', data.loginPacket)
  f.remote.write('position', pose(8))
  await until(() => f.clients.every(c => c.positions.includes(8)))
  assert.deepEqual(f.failures, [])
})

test('a legitimate active teleport acknowledgement survives a concurrent world-cache reset', { timeout: 15000 }, async t => {
  const f = await fixture(t, { ackDelay: (index, id) => index === 0 && id === 7 ? 200 : 0 })
  f.remote.write('respawn', { worldState: data.loginPacket.worldState, copyMetadata: 3 })
  await delay(350)
  assert.equal(f.received.filter(p => p.name === 'teleport_confirm' && p.params.teleportId === 7).length, 1)
  assert.deepEqual(f.failures, [])
})

const launcherJava = 'C:\\Users\\n1tmare_0ff\\AppData\\Roaming\\.tlauncher\\legacy\\Minecraft\\jre\\java-runtime-delta\\windows-x64\\java-runtime-delta\\bin\\java.exe'
for (const ownerJava of [path.join(javaBin, 'java.exe'), ...(fs.existsSync(launcherJava) ? [launcherJava] : [])]) test(`real Java owner exit retains the session: ${ownerJava === launcherJava ? 'launcher Java 21' : 'Java 25'}`, { timeout: 25000 }, async t => {
  const f = await fixture(t, { javaOwner: true, ownerJava })
  const exit = once(f.owner, 'exit')
  f.owner.stdin.end('exit\n')
  assert.equal((await exit)[0], 0)
  f.clients[0].socket.destroy()
  await until(() => f.clients[1].messages > 0)
  f.clients[1].write('position', { x: 3, y: 80, z: 1, flags: {} })
  await until(() => f.received.some(p => p.name === 'position' && p.params.x === 3))
  await reconfigure(f.remote, 8)
  await until(() => f.clients[1].positions.includes(8))
  f.clients[1].write('position', { x: 9, y: 80, z: 1, flags: {} })
  await until(() => f.received.some(p => p.name === 'position' && p.params.x === 9))
  assert.equal(f.logins, 1); assert.equal(f.clients[1].endedFixture, false)
  assert.deepEqual(f.failures, [])
})

test('a genuine server kick reaches both clients with its reason intact', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  f.remote.end('Fixture explicit disconnect')
  await until(() => f.clients.every(c => c.kicks.length))
  for (const c of f.clients) assert.match(JSON.stringify(c.kicks[0]), /Fixture explicit disconnect/)
})


test('world-loaded acknowledgement is owned by the session across observer input and handoff', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  f.clients[1].write('player_loaded', {})
  await until(() => f.received.some(p => p.name === 'player_loaded'))
  f.clients[0].write('player_loaded', {})
  await delay(50)
  assert.equal(f.received.filter(p => p.name === 'player_loaded').length, 1)
  f.remote.write('respawn', { worldState: data.loginPacket.worldState, copyMetadata: 3 })
  f.remote.write('position', pose(9))
  await until(() => f.clients.every(c => c.positions.includes(9)))
  f.clients[1].write('player_loaded', {})
  await until(() => f.received.filter(p => p.name === 'player_loaded').length === 2)
  f.clients[0].write('player_loaded', {})
  await delay(50)
  assert.equal(f.received.filter(p => p.name === 'player_loaded').length, 2)
  assert.deepEqual(f.failures, [])
})


test('control-success message waits for the new active client teleport confirmation', { timeout: 15000 }, async t => {
  const f = await fixture(t, { ackDelay: (index, id) => index === 1 && id >= 1000000000 ? 200 : 0 })
  await until(() => [...f.proxy.peers.values()].every(p => p.worldReady))
  assert.equal(f.proxy.handoff(), true)
  await delay(50)
  assert.equal(f.clients[1].messages, 0)
  assert.equal(f.proxy.pendingTeleport, true)
  await until(() => f.clients[1].messages === 1)
  assert.equal(f.proxy.pendingTeleport, false)
  assert.deepEqual(f.failures, [])
})


test('game pong follows active-client processing and never acknowledges the observer first', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  const seen = [[], []]
  f.clients.forEach((c, i) => c.on('ping', packet => seen[i].push(packet.id)))
  f.remote.write('ping', { id: 501 })
  await until(() => seen.every(ids => ids.includes(501)))
  assert.equal(f.received.filter(p => p.name === 'pong').length, 0)
  f.clients[1].write('pong', { id: 501 })
  await delay(50)
  assert.equal(f.received.filter(p => p.name === 'pong').length, 0)
  f.clients[0].write('pong', { id: 501 })
  await until(() => f.received.some(p => p.name === 'pong' && p.params.id === 501))
  assert.equal(f.received.filter(p => p.name === 'pong' && p.params.id === 501).length, 1)
  assert.deepEqual(f.failures, [])
})

test('pending game pong transfers to the surviving client without a fabricated reply', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  let seen = false
  f.clients[1].on('ping', p => {
    if (p.id === 502) { seen = true; f.clients[1].write('pong', { id: p.id }) }
  })
  f.remote.write('ping', { id: 502 })
  await until(() => seen)
  await delay(50)
  assert.equal(f.received.filter(p => p.name === 'pong').length, 0)
  f.clients[0].socket.destroy()
  await until(() => f.received.some(p => p.name === 'pong' && p.params.id === 502))
  assert.equal(f.received.filter(p => p.name === 'pong').length, 1)
  assert.deepEqual(f.failures, [])
})


test('configuration pong waits for the selected client during a world transition', { timeout: 15000 }, async t => {
  const f = await fixture(t)
  const seen = [false, false]
  f.clients.forEach((c, i) => c.on('ping', p => { if (p.id === 503) seen[i] = true }))
  f.remote.once('configuration_acknowledged', () => {
    f.remote.state = mc.states.CONFIGURATION
    f.remote.write('ping', { id: 503 })
  })
  f.remote.write('start_configuration', {})
  await until(() => seen.every(Boolean))
  assert.equal(f.received.filter(p => p.name === 'pong' && p.params.id === 503).length, 0)
  f.clients[1].write('pong', { id: 503 })
  await delay(50)
  assert.equal(f.received.filter(p => p.name === 'pong' && p.params.id === 503).length, 0)
  f.clients[0].write('pong', { id: 503 })
  await until(() => f.received.some(p => p.name === 'pong' && p.params.id === 503))
  assert.equal(f.received.filter(p => p.name === 'pong' && p.params.id === 503).length, 1)
  assert.deepEqual(f.failures, [])
})
