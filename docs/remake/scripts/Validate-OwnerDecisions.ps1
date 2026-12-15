$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$dir=Join-Path $root 'docs/integrated_rework'
$log=Get-Content (Join-Path $dir 'DESIGN_DECISION_LOG.md') -Raw
$f02=Get-Content (Join-Path $dir '02_CORE_SYSTEMS_AND_GAMEPLAY_LOOP.md') -Raw
$f05=Get-Content (Join-Path $dir '05_MATERIALS_AND_ITEM_CATALOG.md') -Raw
$f07=Get-Content (Join-Path $dir '07_STRUCTURES_AND_WORLDGEN.md') -Raw
$f08=Get-Content (Join-Path $dir '08_ENTITIES_MOBS_AND_BEAST_TAMING.md') -Raw
$arch=Get-Content (Join-Path $dir 'SYSTEM_ARCHITECTURE.md') -Raw
$checks=[Collections.Generic.List[object]]::new()
function AssertDoc($id,$ok,$scope){$checks.Add([pscustomobject]@{Id=$id;Passed=[bool]$ok;Scope=$scope})}
1..8 | ForEach-Object { $id='OAD-R1A-{0:00}' -f $_; AssertDoc $id ($log.Contains("| $id |")) 'Explicit owner decision row' }
$phoenix=($f05 -split "`n" | Where-Object { $_.StartsWith('| **175**') })
AssertDoc 'PHX_RULE' ($phoenix.Contains('30% Max HP') -and $phoenix.Contains('đúng 1 bùa') -and $phoenix.Contains('ICD riêng') -and -not $phoenix.Contains('Chịu chung **Atomic')) 'Catalog row: heal,consumption,source ICD; slot still TBD'
AssertDoc 'PHX_ARCH' ($arch.Contains('Hồi `30% Max HP`') -and -not $arch.Contains('Hồi `25% Max HP`')) 'Active architecture clause'
$collar=($f05 -split "`n" | Where-Object { $_.StartsWith('| **085**') })
AssertDoc 'COLLAR_RULE' ($collar.Contains('5 blocks') -and $collar.Contains('15 HP/phút') -and $collar.Contains('không cộng dồn')) 'Catalog row, independent of appended decision summary'
AssertDoc 'INSURANCE_PRICE' (-not ($f02 -match 'Life Insurance[^\n]*`200 ₳`') -and $f02.Contains('`500 ₳` (`STARTING_VALUE`)')) 'Price correction in active death table'
AssertDoc 'DUAL_UNLOCK' (-not ($f08 -match '(Song Thú|Dual Spirit)[^\n]*Lv 71\+')) 'No active Lv71 dual-unlock statement'
AssertDoc 'ARENA_DOWNED' ($f07.Contains('DOWNED không tính là tử trận thật') -and $f07.Contains('DEAD chỉ được trở lại quan sát')) 'State/death/reconnect clauses'
$tether=($f05 -split "`n" | Where-Object { $_.StartsWith('| **078**') })
AssertDoc 'TAMING_TIME' ($tether.Contains('2.5s; 1.5s') -and -not $tether.Contains('Channeling 3.0s')) 'Catalog taming row'
AssertDoc 'NO_SHARED_900' (-not $f05.Contains('Internal Cooldown chung `900 giây`')) 'Positive shared-900 clause removed; negative prohibition allowed'
$out=Join-Path $root 'docs/remake/r1a-evidence/owner-checks.json'
$checks | ConvertTo-Json -Depth 4 | Set-Content $out -Encoding utf8
$failed=@($checks | Where-Object {-not $_.Passed})
[pscustomobject]@{Checks=$checks.Count;Failures=$failed.Count;Scope='Targeted semantic documentation assertions, no runtime certification'} | ConvertTo-Json
if($failed.Count){$failed | Format-Table;exit 1};exit 0
