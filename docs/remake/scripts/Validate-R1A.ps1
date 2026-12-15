$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$out=Join-Path $root 'docs/remake/r1a-evidence'
New-Item -ItemType Directory -Path $out -Force | Out-Null
$results=[Collections.Generic.List[object]]::new()
function Check([string]$id,[bool]$passed,[string]$scope) {
    $results.Add([pscustomobject]@{Check=$id;Passed=$passed;Scope=$scope})
}
$names=@('00_MASTER_INDEX.md','01_GAME_LORE_AND_WORLD_SETTING.md','02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md','03_MAGIC_SCHOOLS_AND_SKILL_CATALOG.md','04_WEAPONS_TOOLS_FORGING_ENCHANTING.md','05_MATERIALS_AND_ITEM_CATALOG.md','06_BLOCKS_AND_MAGITECH_MACHINES.md','07_STRUCTURES_AND_WORLDGEN.md','08_ENTITIES_MOBS_AND_BEAST_TAMING.md','09_PROFESSIONS_AND_SKILL_TREES.md','10_BIOMES_CATALOG.md','11_DESIGN_IMPROVEMENT_SPEC_AND_IMPLEMENTATION_RULES.md','DESIGN_DECISION_LOG.md','DOCUMENT_AUDIT.md','DOCUMENT_VALIDATION_REPORT.md','SYSTEM_ARCHITECTURE.md')
foreach($name in $names){
    $a=Get-Content (Join-Path $root "docs/integrated_rework/$name") -Raw
    $b=Get-Content (Join-Path $root "docs/$name") -Raw
    Check "MIRROR:$name" ($a -ceq $b) 'Exact text equality only'
}
$f02=Get-Content (Join-Path $root 'docs/integrated_rework/02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md') -Raw
$f05=Get-Content (Join-Path $root 'docs/integrated_rework/05_MATERIALS_AND_ITEM_CATALOG.md') -Raw
$f08=Get-Content (Join-Path $root 'docs/integrated_rework/08_ENTITIES_MOBS_AND_BEAST_TAMING.md') -Raw
$f10=Get-Content (Join-Path $root 'docs/integrated_rework/10_BIOMES_CATALOG.md') -Raw
Check 'PHOENIX_REF' ($f02.Contains('— Item 175')) 'REC-02 reference only; heal remains WAIT_OWNER'
Check 'RADIAL_DECISION' ($f02.Contains('mặc định **Hold G**')) 'REC-09 documented default, no runtime test'
Check 'TETHER_REF' ($f08.Contains('astral_taming_tether` (Item 078)')) 'REC-03 reference'
Check 'WHISTLE_REF' ($f08.Contains('beast_whistle_caller` — Item 086')) 'REC-03 reference'
$evo=($f05 -split "`n" | Where-Object { $_.StartsWith('| **077') })
Check 'EVOLUTION_SUPERSEDES' ($evo.Contains('`+20% Max HP`, `+15% Base Dmg`') -and -not $evo.Contains('`+50% Max HP`')) 'IMP-016 item077 only'
Check 'SEED_EVIDENCE_LABEL' ($f10.Contains('Evidence status: UNVERIFIED') -and -not $f10.Contains('`PASS (<= 12.0%)`')) 'No fabricated seed-sweep acceptance'
$manifest=Import-Csv (Join-Path $root 'docs/remake/baselines/R0-2026-12-15-01/files.csv')
$protected=@($manifest | Where-Object { $_.Path -match '^(src/|assets/|assets_archive/|assets_staging/|tools/|gradle/)' -or $_.Path -in @('build.gradle','gradle.properties','settings.gradle') })
$changed=@($protected | Where-Object { (Get-FileHash -LiteralPath (Join-Path $root $_.Path) -Algorithm SHA256).Hash -ne $_.SHA256 })
Check 'PROTECTED_BASELINE_UNCHANGED' ($changed.Count -eq 0) "Hash compared $($protected.Count) code/resource/asset/tool/build files against R0"
$spec=Join-Path $root 'docs/integrated_rework'
$patterns='phoenix_rebirth|astral_taming_tether|beast_whistle_caller|healing_totem_collar|beast_evolution_catalyst|Song Thú|Dual Spirit|regionRoll|10/10 Seeds|TBD-02-0|lifesaving|35% Max Mana|Spectator|109.*127|128.*136'
Get-ChildItem $spec -Filter '*.md' | Select-String -Pattern $patterns | ForEach-Object {
    [pscustomobject]@{Path=[IO.Path]::GetRelativePath($root,$_.Path).Replace('\','/');Line=$_.LineNumber;Quote=$_.Line}
} | Export-Csv (Join-Path $out 'source-quotes.csv') -Encoding utf8 -NoTypeInformation
$results | ConvertTo-Json -Depth 4 | Set-Content (Join-Path $out 'checks.json') -Encoding utf8
$summary=[ordered]@{UserDate='2026-12-15 Asia/Bangkok';ExecutedUtc=[DateTime]::UtcNow.ToString('o');Checks=$results.Count;Failures=@($results | Where-Object {-not $_.Passed}).Count;GameplayBuildRun=$false;RuntimeRun=$false;Scope='Documentation reconciliation checks only, not full semantic SSOT approval'}
$summary | ConvertTo-Json | Set-Content (Join-Path $out 'summary.json') -Encoding utf8
$summary | ConvertTo-Json
if($summary.Failures){$results | Where-Object {-not $_.Passed} | Format-Table;exit 1}
exit 0
