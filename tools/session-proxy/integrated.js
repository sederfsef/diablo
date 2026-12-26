'use strict'
const readline = require('node:readline')
const fs = require('node:fs')
const path = require('node:path')
const { SessionProxy } = require('./proxy')
function note (event) {
  try { fs.appendFileSync(path.join(__dirname, 'session-events.log'), new Date().toISOString() + ' ' + event + '\n') } catch {}
}
let ownerPipeClosed = false
// Minecraft may exit after handoff. Its closed output pipe must not kill the
// independent session process that still serves the vanilla window.
process.stdout.on('error', () => {
  if (!ownerPipeClosed) { ownerPipeClosed = true; note('OWNER_PIPE_CLOSED') }
})
function send (text) { if (!ownerPipeClosed) process.stdout.write(text) }
const input = readline.createInterface({ input: process.stdin })
input.once('line', async line => {
  input.close()
  process.stdin.pause()
  try {
    const options = JSON.parse(line)
    const proxy = new SessionProxy({ ...options, primaryPort: 0, standbyPort: 0, pairTimeoutMs: 60000 })
    note('SESSION_START')
    proxy.on('motion-diagnostic', snapshot => note('MOTION ' + JSON.stringify(snapshot)))
    const startup = setTimeout(() => { if (!proxy.started) proxy.close() }, 90000)
    proxy.on('failure', error => {
      const code = String(error.code || error.name || 'UNKNOWN').replace(/[^A-Za-z0-9_]/g, '').slice(0, 40)
      note('FAILURE ' + code)
      send('ERROR connection-or-protocol\n')
    })
    proxy.on('stage', state => { note('STAGE ' + state); send('STAGE ' + state + '\n') })
    proxy.on('attached', role => note('ATTACHED ' + role))
    proxy.on('detached', role => note('DETACHED ' + role))
    proxy.on('handoff', role => note('HANDOFF ' + role))
    proxy.on('handoff-confirmed', role => note('HANDOFF_CONFIRMED ' + role))
    proxy.on('world-loaded', role => note('WORLD_LOADED ' + role))
    proxy.on('peer-error', (role, code) => note('PEER_ERROR ' + role + ' ' + String(code).replace(/[^A-Za-z0-9_]/g, '').slice(0, 40)))
    proxy.on('server-disconnect', kind => note('SERVER_DISCONNECT ' + kind))
    proxy.on('upstream-closed', () => note('UPSTREAM_CLOSED'))
    proxy.on('joined', () => { clearTimeout(startup); note('JOINED'); send('JOINED\n') })
    proxy.on('stopped', () => { clearTimeout(startup); note('STOPPED'); send('STOPPED\n') })
    const ports = await proxy.listen()
    send(`READY ${ports.primaryPort} ${ports.standbyPort}\n`)
  } catch { note('STARTUP_ERROR'); send('ERROR startup\n'); process.exitCode = 1 }
})
