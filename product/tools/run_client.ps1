param([ValidateSet('default','dsound','null')][string]$AudioBackend='null',[switch]$Probe,[switch]$ProgressionTest,[switch]$YinYangTest,[switch]$EquipmentTest)
$ErrorActionPreference='Stop'
$productRoot=Split-Path -Parent $PSScriptRoot
$savedBackend=[Environment]::GetEnvironmentVariable('ALSOFT_DRIVERS','Process')
$savedGradle=[Environment]::GetEnvironmentVariable('GRADLE_USER_HOME','Process')
try {
    if($Probe){$AudioBackend='null'}
    $env:GRADLE_USER_HOME=Join-Path $productRoot '.gradle-user'
    if($AudioBackend -eq 'default') {Remove-Item Env:ALSOFT_DRIVERS -ErrorAction SilentlyContinue}
    else {$env:ALSOFT_DRIVERS=$AudioBackend}
    $clientArguments=@('-p',$productRoot,'--no-daemon','runClient')
    if($Probe){$clientArguments+= '-ParcanaProbe'}
    if($ProgressionTest){$clientArguments+= '-ParcanaProgressionTest'}
    if($YinYangTest){$clientArguments+= '-ParcanaYinYangTest'}
    if($EquipmentTest){$clientArguments+= '-ParcanaEquipmentTest'}
    & (Join-Path $productRoot 'gradlew.bat') @clientArguments
    $clientExitCode=$LASTEXITCODE
    if($Probe -and $clientExitCode -eq 0) {
        $reportPath=Join-Path $productRoot 'build/runtime/client-integration.json'
        if(!(Test-Path -LiteralPath $reportPath) -or !((Get-Content -LiteralPath $reportPath -Raw | ConvertFrom-Json).pass)) {$clientExitCode=1}
    }
} finally {
    [Environment]::SetEnvironmentVariable('ALSOFT_DRIVERS',$savedBackend,'Process')
    [Environment]::SetEnvironmentVariable('GRADLE_USER_HOME',$savedGradle,'Process')
}
exit $clientExitCode
