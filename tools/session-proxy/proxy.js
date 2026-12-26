'use strict'

const mc = require('minecraft-protocol')
const nbt = require('prismarine-nbt')
const { EventEmitter } = require('node:events')
const { serialize } = require('node:v8')
const net = require('node:net')
const { Resolver } = require('node:dns').promises
const VERSION = '1.21.11'
const PROTOCOL = 774
const MAX_QUEUE = 32 * 1024 * 1024
const LOCAL_ACKS = new Set(['keep_alive', 'pong', 'teleport_confirm', 'chat_session_update', 'message_acknowledgement'])

// Both clients join BEFORE the upstream login. No world-history replay is used.
class SessionProxy extends EventEmitter {
  constructor (options) {
    super()
    if (!options.host || !options.username) throw new Error('host and username are required')
    if (!['microsoft', 'offline', 'session'].includes(options.auth ?? 'microsoft')) throw new Error('Unsupported auth mode')
    this.options = { port: 25565, auth: 'microsoft', primaryPort: 25566, standbyPort: 25567, ...options }
    if (this.options.auth === 'offline' && !this.options.allowOfflineUpstream && !['127.0.0.1', '::1', 'localhost'].includes(options.host)) {
      throw new Error('Offline mode is only supported for the local test server')
    }
    this.peers = new Map()
    this.servers = []
    this.active = 'primary'
    this.started = false
    this.stopped = false
    this.pose = null
    this.teleport = 1000000000
    this.teleports = new Map()
    this.pings = new Map()
    this.timer = null
    this.mirrorTimer = null
    this.cookies = new Map()
    this.networkGeneration = 0
    this.reconfiguring = false
    this.awaitingWorldPosition = false
    this.worldLoadedForwarded = false
    this.worldEpoch = 0
    this.motionStats = { primary: {}, standby: {}, corrections: 0 }
    this.lastMotionReport = 0
  }

  async listen () {
    try {
      for (const role of ['primary', 'standby']) {
        const server = new mc.Server(VERSION, undefined, true)
        this.servers.push(server)
        server.on('connection', client => this.accept(role, client))
        await new Promise((resolve, reject) => {
          server.once('error', reject)
          server.once('listening', () => { server.removeListener('error', reject); resolve() })
          server.listen(this.options[role + 'Port'], '127.0.0.1')
        })
        server.on('error', error => this.fail(error))
        this.options[role + 'Port'] = server.socketServer.address().port
      }
      this.timer = setInterval(() => {
        try {
          this.emit('motion-diagnostic', { active: this.active, pending: !!this.pendingTeleport,
            configuring: this.reconfiguring, upstream: this.upstream?.state,
            peers: [...this.peers.values()].map(p => ({ role: p.role, ready: p.worldReady, pending: !!p.pendingTeleport, synthetic: p.synthetic.size })),
            counts: this.motionStats })
          for (const peer of this.peers.values()) {
            if (peer.client.state !== mc.states.PLAY || peer.dead) continue
            if (Date.now() - peer.lastAlive > 45000) peer.client.socket.destroy()
            else this.write(peer, 'keep_alive', { keepAliveId: BigInt(Date.now()) })
          }
        } catch (error) { this.fail(error) }
      }, 10000)
      this.mirrorTimer = setInterval(() => {
        try { this.mirror() } catch (error) { this.fail(error) }
      }, 50)
      this.emit('ready', this.options)
      return this.options
    } catch (error) { await this.close(); throw error }
  }

  accept (role, client) {
    const peer = { role, client, queue: [], queuedBytes: 0, dead: false, lastAlive: Date.now(), synthetic: new Set(), retiredSynthetic: new Set(), worldReady: false }
    const timeout = setTimeout(() => client.socket.destroy(), 120000)
    timeout.unref()
    client.on('error', error => {
      this.emit('peer-error', role, error.code || error.name)
      client.socket.destroy()
    })
    client.on('end', () => {
      clearTimeout(timeout)
      clearTimeout(peer.pairTimer)
      peer.dead = true
      if (this.peers.get(role) !== peer) return
      this.peers.delete(role)
      if (this.stopped) return
      if (!this.started) return
      if (this.peers.size === 0) { this.close(); return }
      if (this.active === role) { this.pendingTeleport = false; this.handoff(); this.confirmPings() }
      this.emit('detached', role)
    })
    client.on('packet', (data, meta, parsedRaw, fullRaw) => {
      try {
        const raw = fullRaw || parsedRaw
        peer.lastAlive = Date.now()
        const movement = ['position', 'position_look', 'look', 'flying'].includes(meta.name)
        const stats = this.motionStats[role]
        if (movement) {
          stats.received = (stats.received || 0) + 1
          const reason = meta.state !== mc.states.PLAY || this.upstream?.state !== mc.states.PLAY || this.reconfiguring
            ? 'phase' : role !== this.active ? 'inactive' : this.pendingTeleport ? 'pending' : 'eligible'
          stats[reason] = (stats[reason] || 0) + 1
        }
        if (meta.name === 'teleport_confirm') stats.ackReceived = (stats.ackReceived || 0) + 1
        if (meta.state === mc.states.HANDSHAKING && meta.name === 'set_protocol') {
          if (data.nextState === 1) { client.state = mc.states.STATUS; return }
          if (data.nextState !== 2 || data.protocolVersion !== PROTOCOL) { client.socket.destroy(); return }
          client.state = mc.states.LOGIN
          return
        }
        if (meta.state === mc.states.STATUS) {
          if (meta.name === 'ping_start') client.write('server_info', { response: JSON.stringify({
            version: { name: VERSION, protocol: PROTOCOL }, players: { max: 2, online: this.peers.size },
            description: { text: 'Diadlo shared session: ' + role }
          }) })
          if (meta.name === 'ping') { client.write('ping', data); client.end('Status complete') }
          return
        }
        if (meta.state === mc.states.LOGIN && meta.name === 'login_start') {
          if (this.started || this.peers.has(role)) { client.end('Session already started. Start both windows before joining.'); return }
          peer.username = data.username
          this.peers.set(role, peer)
          this.emit('attached', role)
          peer.pairTimer = setTimeout(() => {
            if (!this.started && !peer.dead) client.end('SessionProxy: second Minecraft window did not connect. Use START-SESSION.cmd to start both windows automatically.')
          }, this.options.pairTimeoutMs ?? 25000)
          peer.pairTimer.unref()
          this.maybeStart()
          if (!this.started) this.emit('waiting', role === 'primary' ? 'standby' : 'primary')
          return
        }
        if (meta.state === mc.states.LOGIN && meta.name === 'login_acknowledged') {
          clearTimeout(timeout)
          client.state = mc.states.CONFIGURATION
          this.flush(peer)
          return
        }
        if (meta.state === mc.states.PLAY && meta.name === 'configuration_acknowledged') {
          client.state = mc.states.CONFIGURATION
          this.flush(peer)
          return
        }
        if (meta.name === 'pong' && [mc.states.CONFIGURATION, mc.states.PLAY].includes(meta.state)) {
          const stats = this.motionStats[role]
          stats.pongsReceived = (stats.pongsReceived || 0) + 1
          const record = this.pings.get(data.id)
          if (record && record.state === meta.state) {
            record.acks.add(role)
            this.confirmPings()
          }
          return
        }
        if (meta.state === mc.states.CONFIGURATION) {
          const leader = this.peers.has(this.active) ? this.active : this.peers.keys().next().value
          if (role === leader && this.upstream?.state === mc.states.CONFIGURATION &&
              (meta.name === 'settings' || meta.name === 'resource_pack_receive' ||
               (meta.name === 'custom_payload' && data.channel !== 'minecraft:brand'))) {
            this.forwardClient(meta.name, data, raw)
          }
          if (meta.name === 'finish_configuration') {
            client.state = mc.states.PLAY
            peer.lastAlive = Date.now()
            this.flush(peer)
            if (!this.peers.has(this.active)) this.handoff()
            this.mirror()
          }
          // Upstream configuration is owned by minecraft-protocol, including
          // known-pack negotiation (empty list -> complete registry payloads).
          return
        }
        if (meta.state !== mc.states.PLAY || !this.upstream || this.upstream.state !== mc.states.PLAY || this.reconfiguring) return
        if (meta.name === 'keep_alive') { peer.lastAlive = Date.now(); return }
        if (meta.name === 'teleport_confirm') {
          if (peer.synthetic.delete(data.teleportId)) {
            this.retireSynthetic(peer, data.teleportId)
            if (peer.pendingTeleport === data.teleportId) {
              peer.pendingTeleport = null
              this.pendingTeleport = false
              this.confirmServerTeleports(peer)
              this.write(peer, 'system_chat', { content: nbt.comp({ text: nbt.string('[SessionProxy] You now control this session.') }), isActionBar: false })
              this.emit('handoff-confirmed', role)
            }
            return
          }
          if (peer.retiredSynthetic.has(data.teleportId)) return
          const teleport = this.teleports.get(data.teleportId)
          if (teleport) {
            teleport.acks.add(role)
            if (teleport.epoch === this.worldEpoch) peer.worldReady = true
            if (role === this.active) this.confirmServerTeleports(peer)
          } else if (role === this.active) {
            // A world reset may retire the local record before the real ACK arrives.
            this.forwardClient(meta.name, data, raw)
          }
          if (!this.peers.has(this.active)) this.handoff()
          return
        }
        if (meta.name === 'player_loaded') {
          peer.worldReady = true
          if (!this.peers.has(this.active)) this.handoff()
          if (!this.worldLoadedForwarded) {
            this.worldLoadedForwarded = true
            this.forwardClient(meta.name, data, raw)
            this.emit('world-loaded', role)
          }
          return
        }
        if (LOCAL_ACKS.has(meta.name) || role !== this.active || this.pendingTeleport) return
        if (meta.name === 'chat_command' || meta.name === 'chat_command_signed') {
          if (data.command === 'diadlo-proxy handoff') { this.handoff(); return }
          this.upstream.chat('/' + data.command)
          return
        }
        if (meta.name === 'chat_message') { this.upstream.chat(data.message); return }
        if (['position', 'position_look', 'look'].includes(meta.name)) {
          if (this.pose) for (const key of ['x', 'y', 'z', 'yaw', 'pitch']) if (data[key] !== undefined) this.pose[key] = data[key]
          this.mirror()
        }
        if (meta.name === 'held_item_slot') {
          for (const other of this.peers.values()) if (other !== peer && other.client.state === mc.states.PLAY) this.write(other, meta.name, { slot: data.slotId })
        }
        this.forwardClient(meta.name, data, raw)
        if (movement) stats.forwarded = (stats.forwarded || 0) + 1
      } catch (error) { this.fail(error) }
    })
  }

  maybeStart () {
    if (this.started || this.peers.size !== 2) return
    this.started = true
    for (const peer of this.peers.values()) clearTimeout(peer.pairTimer)
    this.openUpstream(false)
  }

  openUpstream (transferring) {
    clearTimeout(this.stageTimer)
    this.networkGeneration++
    this.pings.clear()
    const options = this.options
    const auth = options.auth === 'session' ? (client, opts) => {
      const session = options.session
      if (!session?.username || !session?.uuid) throw new Error('Missing client session')
      client.username = session.username
      client.uuid = session.uuid
      client.session = { accessToken: session.accessToken, selectedProfile: { id: session.uuid.replaceAll('-', ''), name: session.username } }
      opts.accessToken = session.accessToken
      opts.haveCredentials = !!session.online
      queueMicrotask(() => opts.connect(client))
    } : options.auth
    const upstream = mc.createClient({
      Client: class extends mc.Client {
        write (name, data) {
          if (transferring && name === 'set_protocol') return super.write(name, { ...data, nextState: 3 })
          return super.write(name, data)
        }
      },
      host: options.host, port: options.port, version: VERSION,
      username: options.username, auth,
      connect: client => { this.connectUpstream(client).catch(error => this.fail(error)) },
      profilesFolder: options.profilesFolder,
      hideErrors: true, clientSettings: { viewDistance: 8 },
      onMsaCode: data => this.emit('auth', data)
    })
    this.upstream = upstream
    upstream.on('error', error => { if (this.upstream === upstream) this.fail(error) })
    upstream.on('state', state => {
      if (this.upstream !== upstream || this.stopped) return
      if (state === mc.states.PLAY) {
        // A server can resume the same world after configuration without a
        // second login/respawn/position packet. Configuration must not latch
        // the movement gate closed until an optional teleport arrives.
        this.reconfiguring = false
        if (this.pose && !transferring) this.awaitingWorldPosition = false
      }
      this.emit('stage', state)
      clearTimeout(this.stageTimer)
      if (state !== mc.states.PLAY) this.stageTimer = setTimeout(() => this.fail(new Error('Server configuration timed out')), 30000)
      if (state === mc.states.CONFIGURATION) {
        // Standard client-brand announcement. Do not impersonate vanilla here.
        const brand = Buffer.from('diadlo-session-proxy')
        upstream.write('custom_payload', { channel: 'minecraft:brand', data: Buffer.concat([Buffer.from([brand.length]), brand]) })
      }
    })
    this.stageTimer = setTimeout(() => this.fail(new Error('Server connection timed out')), 20000)
    upstream.on('connect', () => { if (this.stopped || this.upstream !== upstream) upstream.socket.destroy() })
    upstream.on('end', () => {
      // Give a queued server disconnect packet time to reach the game before
      // ending local sockets, so the real reason is preserved.
      if (!this.stopped && this.upstream === upstream) {
        this.emit('upstream-closed')
        this.remoteCloseTimer = setTimeout(() => this.close(), 150)
      }
    })
    upstream.on('packet', (data, meta, parsedRaw, fullRaw) => {
      try {
        const raw = fullRaw || parsedRaw
        if (this.upstream !== upstream || this.stopped) return
        if (meta.name === 'kick_disconnect' || meta.name === 'disconnect') {
          const reason = JSON.stringify(data.reason, (_, value) => typeof value === 'bigint' ? String(value) : value).toLowerCase()
          const kind = /botfilter/.test(reason) ? 'BOT_FILTER' : /timed?\s*out|timeout/.test(reason) ? 'TIMEOUT' :
            /sound/.test(reason) ? 'SOUND' : /packet|protocol/.test(reason) ? 'PROTOCOL' : 'OTHER'
          this.emit('server-disconnect', kind)
        }
        if (meta.name === 'cookie_request') {
          upstream.write('cookie_response', { key: data.cookie, value: this.cookies.get(data.cookie) })
          return
        }
        if (meta.name === 'store_cookie') {
          if (data.value.length > 5120 || (this.cookies.size >= 64 && !this.cookies.has(data.key))) throw new Error('Cookie cache limit exceeded')
          this.cookies.set(data.key, data.value)
          return
        }
        if (meta.state === mc.states.LOGIN && meta.name === 'success') {
          if (transferring) {
            if (data.uuid !== this.sessionUuid) throw new Error('Transferred server changed player identity')
            return
          }
          this.sessionUuid = data.uuid
          for (const peer of this.peers.values()) peer.client.write('success', {
            uuid: data.uuid, username: data.username, properties: data.properties ?? []
          })
          return
        }
        if (![mc.states.CONFIGURATION, mc.states.PLAY].includes(meta.state)) return
        if (meta.name === 'keep_alive') return // library responds even with no controlling window
        if (meta.name === 'ping') {
          // Game ping is a processing barrier. Only acknowledge it after the
          // selected Minecraft has processed preceding packets and replied.
          if (this.pings.size >= 4096) {
            for (const [id, record] of this.pings) if (record.confirmed) this.pings.delete(id)
            if (this.pings.size >= 4096) throw new Error('Too many unacknowledged game pings')
          }
          this.pings.set(data.id, { state: meta.state, acks: new Set(), confirmed: false })
          for (const peer of this.peers.values()) this.enqueue(peer, meta.state, meta.name, data, raw)
          return
        }
        if (meta.name === 'start_configuration') {
          this.beginReconfiguration()
          return
        }
        if (meta.name === 'transfer') {
          this.transferTo(data)
          return
        }
        if (meta.state === mc.states.PLAY && (meta.name === 'respawn' || meta.name === 'login')) {
          this.resetWorld()
          this.reconfiguring = false
        }
        if (meta.state === mc.states.PLAY && meta.name === 'position') {
          this.motionStats.corrections++
          this.pose = Object.fromEntries(['x', 'y', 'z', 'yaw', 'pitch'].map(key => [key,
            data[key] + (data.flags[key] ? (this.pose?.[key] ?? 0) : 0)]))
          // A newer position supersedes an older unconfirmed correction.
          this.teleports.clear()
          this.teleports.set(data.teleportId, { acks: new Set(), epoch: this.worldEpoch, confirmed: false })
          this.reconfiguring = false
          this.awaitingWorldPosition = false
          if (this.teleports.size > 64) throw new Error('Too many unacknowledged server teleports')
        }
        // Login must match the identity presented to both downstream windows.
        for (const peer of this.peers.values()) this.enqueue(peer, meta.state, meta.name, data, raw)
        if (meta.name === 'position' && !this.peers.has(this.active)) this.handoff()
        if (meta.name === 'login' && !this.hasJoined) { this.hasJoined = true; this.emit('joined') }
      } catch (error) { this.fail(error) }
    })
  }

  async connectUpstream (client) {
    const generation = this.networkGeneration
    let host = this.options.host
    let port = this.options.port
    if (port === 25565 && !net.isIP(host) && host !== 'localhost') {
      // The library's unbounded SRV resolver can stall login for minutes.
      const resolver = new Resolver({ timeout: 1000, tries: 1 })
      try {
        const records = await resolver.resolveSrv('_minecraft._tcp.' + host)
        if (records.length) {
          records.sort((a, b) => a.priority - b.priority)
          host = records[0].name
          port = records[0].port
        }
      } catch {} finally { resolver.cancel() }
    }
    if (this.stopped || generation !== this.networkGeneration) return
    const socket = net.connect({ host, port })
    const timer = setTimeout(() => socket.destroy(new Error('TCP connection timed out')), 10000)
    socket.once('connect', () => clearTimeout(timer))
    socket.once('error', () => clearTimeout(timer))
    client.setSocket(socket)
  }

  resetWorld () {
    this.worldLoadedForwarded = false
    this.worldEpoch++
    this.awaitingWorldPosition = true
    this.pendingTeleport = false
    this.teleports.clear()
    for (const peer of this.peers.values()) {
      peer.worldReady = false
      for (const id of peer.synthetic) this.retireSynthetic(peer, id)
      peer.synthetic.clear()
      peer.pendingTeleport = null
    }
  }

  beginReconfiguration () {
    const already = this.reconfiguring
    this.resetWorld()
    this.reconfiguring = true
    if (already) return
    for (const peer of this.peers.values()) {
      if (peer.client.state === mc.states.PLAY) this.enqueue(peer, mc.states.PLAY, 'start_configuration', {})
    }
  }

  transferTo ({ host, port }) {
    if (typeof host !== 'string' || !host.length || !Number.isInteger(port) || port < 1 || port > 65535) throw new Error('Invalid server transfer destination')
    const now = Date.now()
    if (!this.transferWindow || now - this.transferWindow > 60000) { this.transferWindow = now; this.transferCount = 0 }
    if (++this.transferCount > 8) throw new Error('Server transfer loop')
    for (const peer of this.peers.values()) { peer.queue = []; peer.queuedBytes = 0 }
    this.beginReconfiguration()
    const old = this.upstream
    this.upstream = null // The old socket ending must not close the downstream windows.
    old.socket.destroy()
    this.options = { ...this.options, host, port }
    this.openUpstream(true)
  }

  forwardClient (name, data, raw) {
    if (Buffer.isBuffer(raw)) this.upstream.writeRaw(raw)
    else this.upstream.write(name, data)
  }

  retireSynthetic (peer, id) {
    peer.retiredSynthetic.add(id)
    if (peer.retiredSynthetic.size > 4096) peer.retiredSynthetic.delete(peer.retiredSynthetic.values().next().value)
  }

  confirmPings () {
    const leader = this.peers.get(this.active) || [...this.peers.values()].find(p => !p.dead)
    if (!leader || !this.upstream || this.stopped) return
    for (const [id, record] of this.pings) {
      if (!record.confirmed && record.state === this.upstream.state && record.acks.has(leader.role)) {
        this.upstream.write('pong', { id })
        record.confirmed = true
        const stats = this.motionStats[leader.role]
        stats.pongsForwarded = (stats.pongsForwarded || 0) + 1
      }
    }
  }

  confirmServerTeleports (peer) {
    if (peer.role !== this.active || this.upstream?.state !== mc.states.PLAY) return
    for (const [teleportId, record] of this.teleports) {
      if (record.acks.has(peer.role) && !record.confirmed) {
        record.confirmed = true
        const stats = this.motionStats[peer.role]
        stats.ackForwarded = (stats.ackForwarded || 0) + 1
        this.upstream.write('teleport_confirm', { teleportId })
      }
    }
  }

  enqueue (peer, state, name, data, raw) {
    if (peer.dead) return
    const bytes = Buffer.isBuffer(raw) ? Buffer.from(raw) : null
    const size = bytes ? bytes.length : serialize(data).length
    peer.queuedBytes += size
    if (peer.queuedBytes > MAX_QUEUE) throw new Error('Downstream is not consuming packets')
    peer.queue.push({ state, name, data, raw: bytes, size })
    this.flush(peer)
  }

  flush (peer) {
    while (peer.queue.length && peer.queue[0].state === peer.client.state) {
      const { name, data, raw, size } = peer.queue.shift()
      peer.queuedBytes -= size
      this.write(peer, name, data, raw)
    }
  }

  write (peer, name, data, raw) {
    if (peer.dead) return
    if (peer.client.socket.writableLength > MAX_QUEUE) throw new Error('Downstream socket backlog exceeded')
    if (Buffer.isBuffer(raw)) peer.client.writeRaw(raw)
    else peer.client.write(name, data)
  }

  mirror () {
    if (!this.pose || this.stopped || this.reconfiguring || this.awaitingWorldPosition) return
    for (const peer of this.peers.values()) {
      if (!peer.worldReady || peer.role === this.active || peer.client.state !== mc.states.PLAY || peer.queue.length) continue
      // Only one synthetic teleport outstanding per window. Local acknowledgements
      // never escape to the real server.
      if (peer.synthetic.size) continue
      const teleportId = this.teleport++
      peer.synthetic.add(teleportId)
      this.write(peer, 'position', { ...this.pose, teleportId, dx: 0, dy: 0, dz: 0, flags: {} })
    }
  }

  handoff () {
    if (this.pendingTeleport || this.stopped || this.reconfiguring || this.awaitingWorldPosition) return false
    const next = [...this.peers.values()].find(peer => peer.role !== this.active && peer.worldReady && !peer.dead && !peer.client.ended && !peer.client.socket.destroyed &&
      peer.client.state === mc.states.PLAY && peer.queue.length === 0)
    if (!next || !this.pose) return false
    this.active = next.role
    // Drop movement until the newly active window confirms its authoritative pose.
    this.pendingTeleport = true
    const teleportId = this.teleport++
    next.synthetic.add(teleportId)
    next.pendingTeleport = teleportId
    this.write(next, 'position', { ...this.pose, teleportId, dx: 0, dy: 0, dz: 0, flags: {} })
    this.confirmPings()
    this.emit('handoff', next.role)
    return true
  }

  fail (error) {
    this.emit('failure', error)
    void this.close()
  }

  async close () {
    if (this.stopped) return
    this.stopped = true
    clearInterval(this.timer)
    clearInterval(this.mirrorTimer)
    clearTimeout(this.stageTimer)
    clearTimeout(this.remoteCloseTimer)
    // Destroy even when the upstream has already ended: calling end twice in
    // minecraft-protocol schedules an unnecessary 30-second close timer.
    this.upstream?.socket?.destroy()
    for (const peer of this.peers.values()) peer.client.socket.destroy()
    await Promise.all(this.servers.map(server => new Promise(resolve => {
      if (!server.socketServer?.listening) return resolve()
      for (const client of Object.values(server.clients)) client.socket.destroy()
      server.socketServer.close(resolve)
    })))
    this.emit('stopped')
  }
}

module.exports = { SessionProxy, VERSION }
