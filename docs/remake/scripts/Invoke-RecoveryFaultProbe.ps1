param([ValidateSet('ambiguous_inventory','readonly_inventory')][string]$Scenario)
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$runId='journal_faults'
$intended=Join-Path $root 'run-recovery-validation'
$source=Join-Path $intended 'journal_frozen/after_commit/world'
$world=[IO.Path]::GetFullPath((Join-Path $intended "$runId/$Scenario/world"))
if(-not $world.StartsWith($intended+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'Probe outside disposable root'}
if(Test-Path -LiteralPath $world){throw 'Fresh probe required'}
if(& git -c "safe.directory=$root" status --porcelain -- src build.gradle){throw 'Runtime source must remain frozen'}
$revision=& git -c "safe.directory=$root" rev-parse HEAD
New-Item -ItemType Directory -Path (Split-Path $world -Parent) -Force | Out-Null
Copy-Item -LiteralPath $source -Destination $world -Recurse
$backup=Get-ChildItem (Join-Path $world 'data/transactions') -Filter '*.json.bak' | Select-Object -First 1
$record=Get-Content -LiteralPath $backup.FullName -Raw | ConvertFrom-Json
if($record.stage -ne 'COMMITTED'){throw 'Need a genuine committed journal fixture'}
$journal=Join-Path $world "data/transactions/$($record.id).json"
Copy-Item -LiteralPath $backup.FullName -Destination $journal
foreach($entry in $record.entries){
    if(-not $entry.before){throw 'Probe needs existing before images'}
    [IO.File]::WriteAllBytes((Join-Path $world $entry.path),[Convert]::FromBase64String($entry.before))
}
$player=Join-Path $world "playerdata/$($record.owner).dat"
$attributes=[IO.File]::GetAttributes($player)
if($Scenario -eq 'ambiguous_inventory'){$bytes=[IO.File]::ReadAllBytes($player);$bytes[0]=0x55;[IO.File]::WriteAllBytes($player,$bytes)}
else{[IO.File]::SetAttributes($player,$attributes -bor [IO.FileAttributes]::ReadOnly)}
$paths=@($player,(Join-Path $world 'data/arcanaworld_r2.dat'),$journal)
$before=@{};foreach($path in $paths){$before[$path]=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash}
$output=Join-Path $root "docs/remake/reaudit-evidence/transactions/$runId/$Scenario"
New-Item -ItemType Directory -Path $output -Force | Out-Null
$gradle=Join-Path $root 'gradlew.bat'
$common=@('runRecoveryValidation',"-Parcanaworld_recovery_scenario=$Scenario","-Parcanaworld_recovery_run=$runId",'-Parcanaworld_recovery_phase=verify','--offline','--no-daemon')
$launch=Start-Process -FilePath $gradle -ArgumentList $common -WorkingDirectory $root -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $output 'failed-recovery.log') -RedirectStandardError (Join-Path $output 'failed-recovery-error.log')
$minecraftPid=$null;$deadline=[DateTime]::UtcNow.AddMinutes(5)
while(-not $launch.HasExited){
    $jvm=Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object CommandLine -Match 'net.fabricmc.devlaunchinjector.Main' | Select-Object -First 1
    if($jvm){$minecraftPid=$jvm.ProcessId}
    if([DateTime]::UtcNow -gt $deadline){throw 'Probe timeout; no unrelated process terminated'}
    Start-Sleep -Milliseconds 500
}
if(-not $minecraftPid -or $launch.ExitCode -eq 0){throw 'Expected fault was not exercised'}
$pattern=if($Scenario -eq 'ambiguous_inventory'){'Ambiguous participant'}else{'AccessDeniedException|FileSystemException'}
if(-not(Select-String -LiteralPath (Join-Path $output 'failed-recovery.log') -Pattern $pattern -Quiet)){throw 'Unexpected startup failure; not a valid fault test'}
foreach($path in $paths){if((Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash -ne $before[$path]){throw 'Failed recovery overwrote an original participant'}}
$result=[ordered]@{Scenario=$Scenario;RuntimeRevision=$revision;MinecraftPid=$minecraftPid;ExpectedFailClosed=$true;OriginalsPreserved=$true;RecoveredAfterFaultRemoved=$false}
if($Scenario -eq 'readonly_inventory'){
    [IO.File]::SetAttributes($player,$attributes)
    & $gradle @common *> (Join-Path $output 'repaired-recovery.log')
    if($LASTEXITCODE -ne 0){throw 'Recovery after removing filesystem restriction failed'}
    $verified=Get-Content (Join-Path $world 'recovery_result.json') -Raw | ConvertFrom-Json
    if(-not $verified.crossFileConsistent){throw 'Repaired result inconsistent'}
    $result.RecoveredAfterFaultRemoved=$true
}
$result | ConvertTo-Json | Set-Content (Join-Path $output 'result.json')
$before.GetEnumerator() | ForEach-Object {[pscustomobject]@{File=$_.Key.Substring($world.Length+1);SHA256=$_.Value}} | Export-Csv (Join-Path $output 'original-hashes.csv') -Encoding utf8
$global:LASTEXITCODE=0
$result | ConvertTo-Json
