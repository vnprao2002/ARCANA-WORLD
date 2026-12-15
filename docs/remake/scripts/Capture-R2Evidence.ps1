$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$out=Join-Path $root 'docs/remake/r2-evidence'
New-Item -ItemType Directory -Path $out -Force | Out-Null
$sources=@('run-r2-gametest/logs/latest.log','run-r2-gametest/reports/r2-gametest-results.xml','build/test-results/test/TEST-com.arcanaworld.remake.FoundationTest.xml')
$hashes=@($sources | ForEach-Object {
    $source=Join-Path $root $_; if(-not(Test-Path -LiteralPath $source)){throw "Missing evidence $_"}
    $name=if($_.EndsWith('latest.log')){'gametest-latest.log'}else{Split-Path $_ -Leaf}
    Copy-Item -LiteralPath $source -Destination (Join-Path $out $name)
    [pscustomobject]@{Source=$_;Artifact=$name;SHA256=(Get-FileHash -LiteralPath $source -Algorithm SHA256).Hash}
})
$suites=@(Get-ChildItem (Join-Path $root 'build/test-results/test') -Filter 'TEST-*.xml' | ForEach-Object {([xml](Get-Content $_.FullName -Raw)).testsuite})
$game=[xml](Get-Content (Join-Path $out 'r2-gametest-results.xml') -Raw)
$cases=@($game.SelectNodes('//testcase')); $failures=@($game.SelectNodes('//failure'))
$baseline=Import-Csv (Join-Path $root 'docs/remake/baselines/R0-2026-12-15-01/files.csv')
$protected=@($baseline | Where-Object {$_.Path -match '^(assets/|assets_archive/|assets_staging/|src/main/resources/data/arcanaworld/skills/)'})
$changed=@($protected | Where-Object {(Get-FileHash -LiteralPath (Join-Path $root $_.Path) -Algorithm SHA256).Hash -ne $_.SHA256})
$summary=[ordered]@{UserDate='2026-12-15 Asia/Bangkok';CapturedUtc=[DateTime]::UtcNow.ToString('o');UnitSuites=$suites.Count;UnitTests=($suites|Measure-Object tests -Sum).Sum;UnitFailures=($suites|Measure-Object failures -Sum).Sum;UnitErrors=($suites|Measure-Object errors -Sum).Sum;GameTests=$cases.Count;GameTestFailures=$failures.Count;ProtectedAssetAndSkillFiles=$protected.Count;ProtectedChanged=$changed.Count;MultiplayerValidated=$false;FullLoadPerformanceValidated=$false;RuntimeProfile='remake';CodeRevision=(& git -c "safe.directory=$root" -C $root rev-parse HEAD)}
$summary | ConvertTo-Json | Set-Content (Join-Path $out 'summary.json') -Encoding utf8
$hashes | Export-Csv (Join-Path $out 'artifacts.csv') -NoTypeInformation -Encoding utf8
Get-ChildItem (Join-Path $root 'src') -Recurse -File | ForEach-Object {
    [pscustomobject]@{Path=[IO.Path]::GetRelativePath($root,$_.FullName).Replace('\','/');SHA256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash}
} | Export-Csv (Join-Path $out 'source-hashes.csv') -NoTypeInformation -Encoding utf8
$summary | ConvertTo-Json
if($summary.UnitFailures -or $summary.UnitErrors -or $cases.Count -ne 6 -or $failures.Count -or $changed.Count){throw 'R2 evidence gate failed'}
