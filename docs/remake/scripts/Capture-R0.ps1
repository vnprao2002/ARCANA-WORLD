param([string]$RunId = 'R0-2026-12-15-01')
$ErrorActionPreference = 'Stop'
$root = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
if ($RunId -notmatch '^R0-[0-9-]+$') { throw 'Invalid RunId' }
$out = Join-Path $root "docs/remake/baselines/$RunId"
if (Test-Path -LiteralPath $out) { throw 'Baseline exists; use a new RunId' }
New-Item -ItemType Directory -Path $out | Out-Null
$roots = @('src','docs','assets','assets_archive','assets_staging','tools','gradle')
$files = @($roots | ForEach-Object { Get-ChildItem -LiteralPath (Join-Path $root $_) -Recurse -File -Force })
$files += @(Get-ChildItem -LiteralPath $root -File -Force)
$files = @($files | Where-Object {
    $_.FullName -notlike "$root\docs\remake\*" -and
    $_.FullName -notmatch '[\\/](\.git|node_modules|__pycache__)[\\/]'
} | Sort-Object FullName -Unique)
$evidence = @('build/test-results/test','run/qa_runtime/vertical_slice','run/logs','logs')
$files += @($evidence | ForEach-Object {
    $p = Join-Path $root $_
    if (Test-Path -LiteralPath $p) { Get-ChildItem -LiteralPath $p -Recurse -File }
})
$files = @($files | Sort-Object FullName -Unique)
$manifest = @($files | ForEach-Object {
    [pscustomobject]@{
        Path = [IO.Path]::GetRelativePath($root, $_.FullName).Replace('\','/')
        Bytes = $_.Length
        LastWriteUtc = $_.LastWriteTimeUtc.ToString('o')
        SHA256 = (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash
    }
})
$manifest | Export-Csv (Join-Path $out 'files.csv') -NoTypeInformation -Encoding utf8
$manifest | Group-Object { $_.Path.Split('/')[0] } | ForEach-Object {
    [pscustomobject]@{Root=$_.Name; Files=$_.Count; Bytes=($_.Group | Measure-Object Bytes -Sum).Sum}
} | Export-Csv (Join-Path $out 'roots.csv') -NoTypeInformation -Encoding utf8
$manifest | Where-Object { $_.Path -match '^(assets/|assets_archive/|assets_staging/|src/main/resources/assets/)' } | ForEach-Object {
    [pscustomobject]@{Path=$_.Path; SHA256=$_.SHA256; Provenance='UNVERIFIED'; License='UNVERIFIED'; Decision='REVIEW'; Note='Directory-level license does not establish rights for each model/texture/audio'}
} | Export-Csv (Join-Path $out 'assets.csv') -NoTypeInformation -Encoding utf8
$manifest | Group-Object SHA256 | Where-Object Count -gt 1 | ForEach-Object {
    [pscustomobject]@{SHA256=$_.Name; Copies=$_.Count; Paths=($_.Group.Path -join ' | ')}
} | Export-Csv (Join-Path $out 'duplicate-content.csv') -NoTypeInformation -Encoding utf8
$java = @($files | Where-Object { $_.Extension -eq '.java' -and $_.FullName -like "$root\src\*" })
$java | ForEach-Object {
    $file = $_; $content = Get-Content -LiteralPath $file.FullName -Raw
    [pscustomobject]@{Path=[IO.Path]::GetRelativePath($root,$file.FullName); Lines=($content -split "`n").Count; Package=([regex]::Match($content,'(?m)^package\s+([^;]+);')).Groups[1].Value; Decision='REVIEW_BY_MODULE'}
} | Export-Csv (Join-Path $out 'java.csv') -NoTypeInformation -Encoding utf8
$java | ForEach-Object {
    $file=$_; $content=Get-Content -LiteralPath $file.FullName -Raw
    foreach ($m in [regex]::Matches($content,'(?m)^import\s+(?:static\s+)?(com\.arcanaworld\.[^;]+);')) {
        [pscustomobject]@{Source=[IO.Path]::GetRelativePath($root,$file.FullName); Imports=$m.Groups[1].Value}
    }
} | Export-Csv (Join-Path $out 'internal-imports.csv') -NoTypeInformation -Encoding utf8
$skills = @(Get-ChildItem (Join-Path $root 'src/main/resources/data/arcanaworld/skills') -Recurse -Filter '*.json' | ForEach-Object {
    $d = Get-Content $_.FullName -Raw | ConvertFrom-Json
    [pscustomobject]@{Path=[IO.Path]::GetRelativePath($root,$_.FullName); Id=$d.skill_id; School=$d.school_id; Tier=$d.tier; Target=$d.target_type; Cast=$d.cast_type; CastTicks=$d.cast_ticks; ParameterStatus=$d.parameter_status; Vfx=$d.presentation.vfx_id}
})
$skills | Export-Csv (Join-Path $out 'skills.csv') -NoTypeInformation -Encoding utf8
$suites = @(Get-ChildItem (Join-Path $root 'build/test-results/test') -Filter 'TEST-*.xml' -ErrorAction SilentlyContinue | ForEach-Object { ([xml](Get-Content $_.FullName -Raw)).testsuite })
$summary = [ordered]@{RunId=$RunId; CapturedUtc=[DateTime]::UtcNow.ToString('o'); UserDate='2026-12-15 Asia/Bangkok'; Files=$manifest.Count; JavaFiles=$java.Count; Skills=$skills.Count; HistoricalSuites=$suites.Count; HistoricalTests=($suites | Measure-Object tests -Sum).Sum; HistoricalFailures=($suites | Measure-Object failures -Sum).Sum; HistoricalErrors=($suites | Measure-Object errors -Sum).Sum; FreshBuildRun=$false; FreshRuntimeRun=$false; Exclusions=@('.git','node_modules','__pycache__','docs/remake','Gradle cache','world saves','build outputs except test evidence'); RestoreScope='Captured source/spec/assets/tools/evidence only; not a complete machine or world backup'}
$summary | ConvertTo-Json -Depth 5 | Set-Content (Join-Path $out 'summary.json') -Encoding utf8
Add-Type -AssemblyName System.IO.Compression
$zipPath = Join-Path $out 'baseline.zip'
$stream = [IO.File]::Create($zipPath)
$zip = [IO.Compression.ZipArchive]::new($stream,[IO.Compression.ZipArchiveMode]::Create)
try {
    foreach ($row in $manifest) {
        [IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip,(Join-Path $root $row.Path),$row.Path,[IO.Compression.CompressionLevel]::Optimal) | Out-Null
    }
} finally { $zip.Dispose(); $stream.Dispose() }
$archiveHash = (Get-FileHash -LiteralPath $zipPath -Algorithm SHA256).Hash
$archiveHash | Set-Content (Join-Path $out 'baseline.zip.sha256') -Encoding ascii
$read = [IO.Compression.ZipFile]::OpenRead($zipPath)
try {
    if ($read.Entries.Count -ne $manifest.Count) { throw 'Archive entry count mismatch' }
    $index=@{}; foreach ($row in $manifest) { $index[$row.Path]=$row.SHA256 }
    foreach ($entry in $read.Entries) {
        $entryStream=$entry.Open(); $hasher=[Security.Cryptography.SHA256]::Create()
        try { $hash=[Convert]::ToHexString($hasher.ComputeHash($entryStream)) }
        finally { $entryStream.Dispose(); $hasher.Dispose() }
        if ($hash -ne $index[$entry.FullName]) { throw "Archive hash mismatch: $($entry.FullName)" }
    }
} finally { $read.Dispose() }
[pscustomobject]@{RunId=$RunId; Files=$manifest.Count; ArchiveVerified=$true; ArchiveSHA256=$archiveHash; Output=$out} | ConvertTo-Json
