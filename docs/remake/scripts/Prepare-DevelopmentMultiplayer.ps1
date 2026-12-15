param()
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$run=Join-Path $root 'run-runtime-server'
New-Item -ItemType Directory -Path $run -Force | Out-Null
$path=Join-Path $run 'server.properties'
$lines=if(Test-Path -LiteralPath $path){Get-Content -LiteralPath $path}else{@('#Local offline development only; never expose to a public network')}
$settings=[ordered]@{'server-ip'='127.0.0.1';'server-port'='25565';'online-mode'='false';'max-players'='2';'view-distance'='6';'simulation-distance'='4';'enable-rcon'='false';'enable-query'='false';'level-name'='transaction_validation';'pvp'='true';'spawn-protection'='0'}
foreach($key in $settings.Keys){
    $pattern='^'+[regex]::Escape($key)+'=.*$'
    if($lines -match $pattern){$lines=$lines -replace $pattern,($key+'='+$settings[$key])}else{$lines+=($key+'='+$settings[$key])}
}
$lines | Set-Content -LiteralPath $path
$eula=Join-Path $run 'eula.txt'
if(-not(Test-Path -LiteralPath $eula)){@('#Owner must personally read and accept https://www.minecraft.net/en-us/eula','eula=false') | Set-Content -LiteralPath $eula}
Write-Output 'Prepared localhost offline development server. Existing EULA choice preserved; no client/server launched.'
