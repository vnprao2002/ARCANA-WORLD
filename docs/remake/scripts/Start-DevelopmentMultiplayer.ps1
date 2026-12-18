param()
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$eula=Join-Path $root 'run-runtime-server/eula.txt'
if(-not(Test-Path -LiteralPath $eula) -or -not(Select-String -LiteralPath $eula -Pattern '^eula=true$' -Quiet)){throw 'BLOCKED_ENVIRONMENT: Owner must read and accept EULA in run-runtime-server/eula.txt; no setting was changed'}
$config=Get-Content -LiteralPath (Join-Path $root 'run-runtime-server/server.properties') -Raw
if($config -notmatch '(?m)^server-ip=127\.0\.0\.1\r?$' -or $config -notmatch '(?m)^online-mode=false\r?$'){throw 'Require localhost-only offline development server; never expose unauthenticated identities to a public network'}
$free=(Get-CimInstance Win32_OperatingSystem).FreePhysicalMemory/1MB
if($free -lt 6){throw "BLOCKED_ENVIRONMENT: available RAM $([math]::Round($free,2))GiB; launcher preflight requires6GiB for3Minecraft JVMs and Gradle overhead (technical guard, not gameplay budget)"}
$logs=Join-Path $root 'run-runtime-server/multiplayer-launch'
New-Item -ItemType Directory -Path $logs -Force | Out-Null
$gradle=Join-Path $root 'gradlew.bat'
if(Get-NetTCPConnection -State Listen -LocalPort 25565 -ErrorAction SilentlyContinue){throw 'Port25565 already occupied; refusing to connect test clients to an unverified server'}
$common=@('-Parcanaworld_runtime=remake','--offline','--no-daemon','-Dorg.gradle.jvmargs=-Xmx512m')
$server=Start-Process -FilePath $gradle -ArgumentList (@('runServer')+$common) -WorkingDirectory $root -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $logs 'server.log') -RedirectStandardError (Join-Path $logs 'server-error.log')
$deadline=[DateTime]::UtcNow.AddMinutes(4)
while(-not(Get-NetTCPConnection -State Listen -LocalPort 25565 -ErrorAction SilentlyContinue)){
    if($server.HasExited){throw 'Development server stopped; inspect launch log'}
    if([DateTime]::UtcNow -gt $deadline){throw 'Server readiness timeout; no client launched'}
    Start-Sleep -Milliseconds 500
}
# Launch sequentially: Loom launch configuration files are shared within this checkout.
foreach($slot in @('A','B')){
    $task='runValidationClient'+$slot
    $started=[DateTime]::UtcNow
    Start-Process -FilePath $gradle -ArgumentList (@($task,'-Parcanaworld_protocol_probe=true')+$common) -WorkingDirectory $root -WindowStyle Hidden -RedirectStandardOutput (Join-Path $logs "client-$slot.log") -RedirectStandardError (Join-Path $logs "client-$slot-error.log")
    $clientLog=Join-Path $root ("run-runtime-client/"+$slot.ToLower()+"/logs/latest.log")
    $deadline=[DateTime]::UtcNow.AddMinutes(5)
    while(-not(Test-Path -LiteralPath $clientLog) -or (Get-Item -LiteralPath $clientLog).LastWriteTimeUtc -lt $started -or -not(Select-String -LiteralPath $clientLog -Pattern 'OWNER-LOCAL-S2C' -Quiet)){
        if([DateTime]::UtcNow -gt $deadline){throw "Client$slot readiness timeout; inspect actual window/log. No multiplayer PASS inferred"}
        Start-Sleep -Milliseconds 500
    }
}
Write-Output 'Two development clients produced owner-local protocol traffic. Execute runbook scenarios and capture evidence; official account authentication is NOT validated.'
