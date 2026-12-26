param([string]$Config = "$PSScriptRoot\config.json")
$ErrorActionPreference = 'Stop'
if (-not (Test-Path -LiteralPath "$PSScriptRoot\node_modules\minecraft-protocol")) {
    Push-Location $PSScriptRoot
    try { & npm.cmd ci; if ($LASTEXITCODE -ne 0) { throw 'npm ci failed' } } finally { Pop-Location }
}
if (-not (Test-Path -LiteralPath $Config)) {
    throw 'Copy config.example.json to config.json and fill in the server and Microsoft account.'
}
# Independent console process: closing Minecraft does not own this lifetime.
& node "$PSScriptRoot\cli.js" $Config
