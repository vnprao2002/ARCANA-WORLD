param([ValidateSet('prepared','inventory_saved','mod_saved','committed')][string]$Scenario='prepared',[string]$RunId=('run_'+(Get-Date -Format yyyyMMdd_HHmmss)))
$ErrorActionPreference='Stop'
if($RunId -notmatch '^[a-z0-9_]+$'){throw 'Invalid run ID'}
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$world=[IO.Path]::GetFullPath((Join-Path $root "run-recovery-validation/$RunId/$Scenario/world"))
$intended=Join-Path $root 'run-recovery-validation'
if(-not $world.StartsWith($intended+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'World outside disposable root'}
if(Test-Path -LiteralPath $world){throw 'Require a fresh disposable scenario; no existing world will be deleted'}
$run=Split-Path $world -Parent
$output=Join-Path $root "docs/remake/reaudit-evidence/acceptance/$RunId/$Scenario"
New-Item -ItemType Directory -Path (Join-Path $run 'reports'),$output -Force | Out-Null
$gradle=Join-Path $root 'gradlew.bat'
$common=@('runRecoveryValidation',"-Parcanaworld_recovery_scenario=$Scenario","-Parcanaworld_recovery_run=$RunId",'--offline','--no-daemon')
$launch=Start-Process -FilePath $gradle -ArgumentList ($common+@('-Parcanaworld_recovery_phase=crash')) -WorkingDirectory $root -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $output 'crash-launch.log') -RedirectStandardError (Join-Path $output 'crash-launch-error.log')
$marker=Join-Path $world 'recovery_checkpoint.json'
$deadline=[DateTime]::UtcNow.AddMinutes(6)
while(-not(Test-Path -LiteralPath $marker)){
    if($launch.HasExited){throw "Recovery JVM exited before checkpoint: $($launch.ExitCode)"}
    if([DateTime]::UtcNow -gt $deadline){throw 'Checkpoint timeout; no arbitrary process was terminated'}
    Start-Sleep -Milliseconds 200
}
$point=Get-Content -LiteralPath $marker -Raw | ConvertFrom-Json
$target=Get-CimInstance Win32_Process -Filter "ProcessId = $($point.pid)"
if($target.Name -ne 'java.exe' -or $target.CommandLine -notmatch 'net.fabricmc.devlaunchinjector.Main'){throw 'Refusing to terminate unexpected process'}
Stop-Process -Id $point.pid -Force
$launch.WaitForExit(30000) | Out-Null
Copy-Item -LiteralPath $marker -Destination (Join-Path $output 'checkpoint.json')
Copy-Item -LiteralPath (Join-Path $run 'logs/latest.log') -Destination (Join-Path $output 'abrupt-server.log')
& $gradle @common '-Parcanaworld_recovery_phase=verify' *> (Join-Path $output 'restart-launch.log')
if($LASTEXITCODE -ne 0){throw "Recovery verification exited $LASTEXITCODE"}
Copy-Item -LiteralPath (Join-Path $world 'recovery_result.json') -Destination (Join-Path $output 'result.json')
Copy-Item -LiteralPath (Join-Path $run 'reports/recovery-results.xml') -Destination (Join-Path $output 'restart-tests.xml')
Get-Content -LiteralPath (Join-Path $output 'result.json') -Raw
