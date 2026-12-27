param(
    [Parameter(Mandatory)]
    [string] $KeyDirectory,
    [string] $BuildTools = (Join-Path $env:ANDROID_HOME 'build-tools\36.0.0')
)

$ErrorActionPreference = 'Stop'
$apksigner = Join-Path $BuildTools 'apksigner.bat'
$output = Join-Path $PSScriptRoot 'app\build\outputs\apk\release'
$apk = Join-Path $output 'Dexor-release-aosp.apk'

& $apksigner sign --key (Join-Path $KeyDirectory 'testkey.pk8') `
    --cert (Join-Path $KeyDirectory 'testkey.x509.pem') `
    --v4-signing-enabled false --out $apk (Join-Path $output 'app-release-unsigned.apk')
if ($LASTEXITCODE -ne 0) { throw 'APK signing failed' }

& $apksigner verify --verbose --print-certs $apk
if ($LASTEXITCODE -ne 0) { throw 'APK signature verification failed' }
Get-Item -LiteralPath $apk
