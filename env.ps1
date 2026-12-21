$jdkHome = Join-Path $PSScriptRoot '.tools\jdk'
$jdkBin = Join-Path $jdkHome 'bin'
if (-not (Test-Path -LiteralPath (Join-Path $jdkHome 'bin\java.exe'))) {
    throw "项目内的 JDK 未找到。预期位置为 $jdkHome"
}

$env:JAVA_HOME = $jdkHome
$env:Path = $jdkBin + ';' + $env:Path
Write-Host "当前 PowerShell 进程已使用项目内的 JDK。JAVA_HOME=$env:JAVA_HOME"
