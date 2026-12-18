param([ValidatePattern('^[a-z0-9_]+$')][string]$Scenario='prepared',[ValidatePattern('^[a-z0-9_]+$')][string]$RunId=('run_'+(Get-Date -Format yyyyMMdd_HHmmss)))
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$world=[IO.Path]::GetFullPath((Join-Path $root "run-recovery-validation/$RunId/$Scenario/world"))
$intended=Join-Path $root 'run-recovery-validation'
if(-not $world.StartsWith($intended+[IO.Path]::DirectorySeparatorChar,[StringComparison]::OrdinalIgnoreCase)){throw 'World outside disposable root'}
if(Test-Path -LiteralPath $world){throw 'Require a fresh disposable scenario; no existing world will be deleted'}
$dirty=& git -c "safe.directory=$root" status --porcelain -- src build.gradle
if($dirty){throw 'Freeze source/build in a commit before crash testing'}
$revision=& git -c "safe.directory=$root" rev-parse HEAD
$faultMode=($Scenario -split '__')[-1]
$run=Split-Path $world -Parent
$output=Join-Path $root "docs/remake/reaudit-evidence/transactions/$RunId/$Scenario"
New-Item -ItemType Directory -Path (Join-Path $run 'reports'),$output -Force | Out-Null
Get-ChildItem (Join-Path $root 'src') -Recurse -File | Sort-Object FullName | ForEach-Object { [pscustomobject]@{Path=$_.FullName.Substring($root.Length+1).Replace('\','/');SHA256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash} } | Export-Csv (Join-Path $output 'source-hashes.csv') -NoTypeInformation -Encoding utf8
[ordered]@{Revision=$revision;Scenario=$Scenario;RunId=$RunId;StartedUtc=[DateTime]::UtcNow.ToString('o');EmbeddedActors=$true;Scope='Disposable Minecraft JVM; not real-client multiplayer'} | ConvertTo-Json | Set-Content (Join-Path $output 'provenance.json')
Get-ChildItem (Join-Path $root 'build/libs') -Filter '*.jar' | ForEach-Object {[pscustomobject]@{File=$_.Name;SHA256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}} | Export-Csv (Join-Path $output 'production-artifact-hashes.csv') -NoTypeInformation -Encoding utf8
$gradle=Join-Path $root 'gradlew.bat'
$common=@('runRecoveryValidation',"-Parcanaworld_recovery_scenario=$Scenario","-Parcanaworld_recovery_run=$RunId",'--offline','--no-daemon')
$phases=@('crash');if($faultMode.StartsWith('recovery_')){$phases+=@('recover_crash')}
foreach($phase in $phases){
    $launch=Start-Process -FilePath $gradle -ArgumentList ($common+@("-Parcanaworld_recovery_phase=$phase")) -WorkingDirectory $root -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $output "$phase-launch.log") -RedirectStandardError (Join-Path $output "$phase-error.log")
    $marker=Join-Path $world 'recovery_checkpoint.json';$deadline=[DateTime]::UtcNow.AddMinutes(6);$point=$null
    while($true){
        if(Test-Path -LiteralPath $marker){try{$candidate=Get-Content -LiteralPath $marker -Raw | ConvertFrom-Json;if($candidate.pid -and $candidate.phase -eq $phase){$point=$candidate;break}}catch{}}
        if($launch.HasExited){throw "Recovery JVM exited before $phase checkpoint: $($launch.ExitCode)"}
        if([DateTime]::UtcNow -gt $deadline){throw 'Checkpoint timeout; no arbitrary process was terminated'}
        Start-Sleep -Milliseconds 200
    }
    if($faultMode -ne 'save_failure'){
        $target=Get-CimInstance Win32_Process -Filter "ProcessId = $($point.pid)"
        if($target.Name -ne 'java.exe' -or $target.CommandLine -notmatch 'net.fabricmc.devlaunchinjector.Main'){throw 'Refusing unexpected process'}
        Stop-Process -Id $point.pid -Force
    }
    if(-not $launch.WaitForExit(30000)){throw 'Disposable launcher did not stop; verification was not started'}
    Copy-Item -LiteralPath $marker -Destination (Join-Path $output "checkpoint-$phase.json")
    Copy-Item -LiteralPath (Join-Path $run 'logs/latest.log') -Destination (Join-Path $output "$phase-server.log")
}
if($faultMode -eq 'corrupt_journal'){
    $record=Join-Path $world "data/transactions/$($point.transaction).json"
    Add-Content -LiteralPath $record -Value '!'
    $corruptHash=(Get-FileHash -LiteralPath $record -Algorithm SHA256).Hash
    $playerFile=Join-Path $world "playerdata/$($point.player).dat"
    $modFile=Join-Path $world 'data/arcanaworld_r2.dat'
    $playerHash=(Get-FileHash -LiteralPath $playerFile -Algorithm SHA256).Hash
    $modHash=(Get-FileHash -LiteralPath $modFile -Algorithm SHA256).Hash
}
& $gradle @common '-Parcanaworld_recovery_phase=verify' *> (Join-Path $output 'restart-launch.log')
if($faultMode -eq 'corrupt_journal'){
    if($LASTEXITCODE -eq 0 -or -not(Select-String -LiteralPath (Join-Path $output 'restart-launch.log') -Pattern 'Journal recovery rejected' -Quiet)){throw 'Corrupt journal did not fail closed'}
    if((Get-FileHash -LiteralPath $record -Algorithm SHA256).Hash -ne $corruptHash -or (Get-FileHash -LiteralPath $playerFile -Algorithm SHA256).Hash -ne $playerHash -or (Get-FileHash -LiteralPath $modFile -Algorithm SHA256).Hash -ne $modHash){throw 'Corrupt recovery overwrote original data'}
    if(-not(Get-ChildItem -LiteralPath (Split-Path $record -Parent) -Filter '*.quarantine-*')){throw 'Missing corrupt journal quarantine'}
    [ordered]@{scenario=$Scenario;expectedFailClosed=$true;originalsPreserved=$true;quarantineVerified=$true;consistencyRequirementPassed=$true} | ConvertTo-Json | Set-Content (Join-Path $output 'result.json')
}else{
    if($LASTEXITCODE -ne 0){throw "Recovery verification exited $LASTEXITCODE"}
    Copy-Item -LiteralPath (Join-Path $world 'recovery_result.json') -Destination (Join-Path $output 'result.json')
    Copy-Item -LiteralPath (Join-Path $run 'reports/recovery-results.xml') -Destination (Join-Path $output 'restart-tests.xml')
}
Get-ChildItem -LiteralPath $output -File | Where-Object Name -ne 'artifact-hashes.csv' | ForEach-Object {[pscustomobject]@{File=$_.Name;SHA256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}} | Export-Csv (Join-Path $output 'artifact-hashes.csv') -NoTypeInformation -Encoding utf8
Get-Content -LiteralPath (Join-Path $output 'result.json') -Raw
$global:LASTEXITCODE=0 # Expected startup failure is a successful negative requirement only after every preservation assertion.
