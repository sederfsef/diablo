'use strict'
const fs = require('node:fs')
const path = require('node:path')
const readline = require('node:readline')
const { Authflow, Titles } = require('prismarine-auth')
const { SessionProxy } = require('./proxy')

async function main () {
  if (!process.argv[2] || process.argv.includes('--help')) {
    console.log('Usage: node cli.js config.json\nConnect Diadlo to 127.0.0.1:25566 and vanilla 1.21.11 to 127.0.0.1:25567.\nConsole commands: handoff, status, stop. Both clients must join before the upstream starts.')
    return
  }
  const configPath = path.resolve(process.argv[2])
  const config = JSON.parse(fs.readFileSync(configPath, 'utf8'))
  config.profilesFolder = path.resolve(path.dirname(configPath), '.auth-cache')
  const onMsaCode = data => console.log('Microsoft login:', data.verification_uri, 'code:', data.user_code)
  // Finish interactive login BEFORE vanilla windows begin their login timeout.
  if ((config.auth ?? 'microsoft') === 'microsoft') {
    console.log('Preparing Microsoft login before opening local ports...')
    const flow = new Authflow(config.username, config.profilesFolder, {
      authTitle: Titles.MinecraftNintendoSwitch, deviceType: 'Nintendo', flow: 'live'
    }, onMsaCode)
    await flow.getMinecraftJavaToken({ fetchProfile: true, fetchCertificates: true })
  }
  const proxy = new SessionProxy(config)
  proxy.on('auth', data => {
    // Display only the interactive device-login instructions; never log tokens.
    onMsaCode(data)
  })
  proxy.on('ready', options => console.log(`Diadlo: 127.0.0.1:${options.primaryPort}; vanilla: 127.0.0.1:${options.standbyPort}`))
  proxy.on('attached', role => console.log('Connected:', role))
  proxy.on('waiting', role => console.log('Waiting for second Minecraft window:', role))
  proxy.on('joined', () => console.log('Upstream joined once; waiting windows share this connection.'))
  proxy.on('handoff', role => console.log('Control:', role))
  proxy.on('detached', role => console.log('Window disconnected:', role))
  proxy.on('failure', () => { console.error('Session failed. Check server compatibility and Microsoft sign-in.'); process.exitCode = 1 })
  const input = readline.createInterface({ input: process.stdin, output: process.stdout })
  input.on('line', line => {
    switch (line.trim()) {
      case 'handoff': console.log(proxy.handoff() ? 'Transferred.' : 'Other window is not ready.'); break
      case 'status': console.log({ active: proxy.active, clients: [...proxy.peers.keys()], upstream: proxy.upstream?.state ?? 'waiting' }); break
      case 'stop': void proxy.close(); break
    }
  })
  proxy.on('stopped', () => input.close())
  for (const signal of ['SIGINT', 'SIGTERM']) process.on(signal, () => { void proxy.close() })
  try { await proxy.listen() } catch (error) { input.close(); throw error }
}
if (require.main === module) main().catch(() => { console.error('Proxy startup failed. Check config, Node.js >=22 and available ports.'); process.exitCode = 1 })
