param([string]$Maven, [switch]$Offline)
$ErrorActionPreference='Stop'
$back=Join-Path $PSScriptRoot 'food-delivery-backend'
$front=Join-Path $PSScriptRoot 'food-delivery-frontend'
if (!$Maven) { $Maven=Join-Path $back 'mvnw.cmd' }
if (!$env:JAVA_HOME) {throw 'Select JDK 21 using JAVA_HOME before running.'}
if (Get-NetTCPConnection -State Listen -ErrorAction SilentlyContinue | Where-Object LocalPort -in 3000,18127) {throw 'Ports 3000 and 18127 must be free for the isolated demo.'}
$api=$null
$oldScreenshots=$env:ORDER_SCREENSHOTS
Push-Location $front
try {
    if (!(Test-Path node_modules/playwright-core)) {
        & npm.cmd ci
        if ($LASTEXITCODE) {throw 'npm ci failed'}
    }
    foreach ($task in 'lint','test','build') {
        & npm.cmd run $task
        if ($LASTEXITCODE) {throw "Frontend $task failed"}
    }
    Set-Location $back
    $options=@('-Djacoco.append=false','test')
    if ($Offline) { $options=@('-o')+$options }
    & $Maven @options
    if ($LASTEXITCODE) {throw 'Maven tests failed'}
    $live=@('-Dtest=Lab1EvidenceIT','-Djacoco.skip=true','test')
    if ($Offline) { $live=@('-o')+$live }
    & $Maven @live
    if ($LASTEXITCODE) {throw 'Live API validation checks failed'}
    $report=Get-Item 'target/surefire-reports/TEST-mk.ukim.finki.fooddeliverybackend.api.OrderApiTest.xml'
    $suite=([xml](Get-Content -LiteralPath $report.FullName -Raw)).testsuite
    # Start the compiled application with the resolved dependencies, excluding test resources.
    $paths=($suite.properties.property | Where-Object name -eq 'java.class.path').value.Split(';')
    $cp=$paths | Where-Object {$_ -and $_ -notmatch 'target[\\/]test-classes'}
    $run=(New-Item -ItemType Directory -Force -Path 'target/order-checks').FullName
    $argsFile=Join-Path $run 'classpath.args'
    [IO.File]::WriteAllText($argsFile,('-cp "'+(($cp -join ';').Replace('\','/'))+'"'),[Text.UTF8Encoding]::new($false))
    $options='@"'+$argsFile+'" mk.ukim.finki.fooddeliverybackend.FoodDeliveryBackendApplication --server.address=127.0.0.1 --server.port=18127'
    $api=Start-Process -FilePath "$env:JAVA_HOME/bin/java.exe" -ArgumentList $options -WindowStyle Hidden -PassThru -RedirectStandardOutput "$run/api.log" -RedirectStandardError "$run/error.log"
    for ($i=0;$i -lt 90;$i++) {
        if ($api.HasExited) {throw "Server stopped. See $run"}
        if (Select-String -Path "$run/api.log" -Pattern 'Started FoodDeliveryBackendApplication' -Quiet) {break}
        Start-Sleep -Seconds 1
    }
    if ($i -eq 90) {throw "Server not ready. See $run"}
    Set-Location $front
    $env:ORDER_SCREENSHOTS=$run
    & npm.cmd run test:orders
    if ($LASTEXITCODE) {throw 'Browser checks failed'}
    Write-Host "Verified. Screenshots in $run"
} finally {
    if ($api -and !$api.HasExited) { $api.Kill(); $api.WaitForExit() }
    $env:ORDER_SCREENSHOTS=$oldScreenshots
    Pop-Location
}
