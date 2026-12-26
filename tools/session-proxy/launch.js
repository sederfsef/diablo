'use strict'
const fs = require('node:fs')
const path = require('node:path')
const net = require('node:net')
const { spawn } = require('node:child_process')

function portBusy (port) {
  return new Promise(resolve => {
    const socket = net.connect({ host: '127.0.0.1', port })
    let done = false
    const finish = value => { if (!done) { done = true; socket.destroy(); resolve(value) } }
    socket.setTimeout(1000)
    socket.on('connect', () => finish(true))
    socket.on('error', () => finish(false))
    socket.on('timeout', () => finish(false))
  })
}

async function main () {
  const config = JSON.parse(fs.readFileSync(path.join(__dirname, 'config.json'), 'utf8'))
  const profiles = JSON.parse(fs.readFileSync(path.join(__dirname, 'launch-profiles.json'), 'utf8'))
  if (!Array.isArray(profiles) || profiles.length !== 2) throw new Error('Exactly two launch profiles are required')
  for (const profile of profiles) {
    if (!['primary', 'standby'].includes(profile.role) || !fs.existsSync(profile.exe) || !fs.existsSync(profile.argsFile) || !fs.existsSync(profile.cwd)) {
      throw new Error('Game launch profile is missing or invalid')
    }
  }
  if ((await Promise.all([config.primaryPort ?? 25566, config.standbyPort ?? 25567].map(portBusy))).some(Boolean)) {
    throw new Error('SessionProxy is already running. Close its previous session before starting a new pair.')
  }
  console.log('Starting proxy. Both Minecraft windows will connect automatically. Leave this console open.')
  const child = spawn(process.execPath, [path.join(__dirname, 'cli.js'), path.join(__dirname, 'config.json')], {
    cwd: __dirname, windowsHide: true, stdio: ['pipe', 'pipe', 'pipe']
  })
  let launched = false
  let output = ''
  child.stdout.on('data', chunk => {
    process.stdout.write(chunk)
    output = (output + chunk.toString()).slice(-4000)
    if (!launched && /Diadlo: 127\.0\.0\.1:/.test(output)) {
      launched = true
      for (const profile of profiles) {
        const log = fs.openSync(path.join(profile.cwd, 'auto-launch.log'), 'w')
        const game = spawn(profile.exe, ['@' + profile.argsFile], {
          cwd: profile.cwd, detached: true, windowsHide: false, stdio: ['ignore', log, log]
        })
        fs.closeSync(log)
        game.on('error', () => console.error('Game did not start:', profile.role))
        game.unref()
        console.log('Starting Minecraft:', profile.role)
      }
    }
  })
  child.stderr.on('data', chunk => process.stderr.write(chunk))
  child.on('error', () => { console.error('Proxy did not start.'); process.exitCode = 1 })
  child.on('exit', code => { process.exitCode = code ?? 1 })
  process.stdin.on('data', chunk => { if (!child.stdin.destroyed) child.stdin.write(chunk) })
  child.on('exit', () => process.stdin.pause())
  for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => child.kill())
}
if (require.main === module) main().catch(error => { console.error(error.message); process.exitCode = 1 })
module.exports = { portBusy }
