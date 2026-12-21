$ErrorActionPreference = 'Stop'
[Console]::InputEncoding = [System.Text.Encoding]::UTF8
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

$projectDir = $PSScriptRoot
$jdkHome = Join-Path $projectDir '.tools\jdk'
$jdkBin = Join-Path $jdkHome 'bin'
$java = Join-Path $jdkHome 'bin\javaw.exe'

if (-not (Test-Path -LiteralPath $java)) {
    throw "项目内的 JDK 未找到。预期位置为 $java"
}

& (Join-Path $projectDir 'build.ps1')
if ($LASTEXITCODE -ne 0) {
    throw "项目编译失败。"
}

$env:JAVA_HOME = $jdkHome
$env:Path = $jdkBin + ';' + $env:Path
$buildDir = Join-Path $projectDir 'out'

$classPathArgument = '"' + $buildDir + '"'
Start-Process -FilePath $java -ArgumentList @(
    '-Dfile.encoding=UTF-8',
    '-Dsun.stdout.encoding=UTF-8',
    '-Dsun.stdin.encoding=UTF-8',
    '-cp',
    $classPathArgument,
    'Main'
) -WorkingDirectory $projectDir -WindowStyle Normal

Write-Host '图形界面已启动。'
