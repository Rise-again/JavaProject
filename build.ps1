$ErrorActionPreference = 'Stop'
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8

$projectDir = $PSScriptRoot
$jdkHome = Join-Path $projectDir '.tools\jdk'
$jdkBin = Join-Path $jdkHome 'bin'
$javac = Join-Path $jdkHome 'bin\javac.exe'
$buildDir = Join-Path $projectDir 'out'
$sourceDir = Join-Path $projectDir 'src'

if (-not (Test-Path -LiteralPath $javac)) {
    throw "项目内的 JDK 未找到。预期位置为 $javac"
}

$env:JAVA_HOME = $jdkHome
$env:Path = $jdkBin + ';' + $env:Path

$sourceFiles = @(Get-ChildItem -LiteralPath $sourceDir -Filter '*.java' -File | ForEach-Object { $_.FullName })
if ($sourceFiles.Count -eq 0) {
    throw "没有找到 Java 源文件。"
}

New-Item -ItemType Directory -Force -Path $buildDir | Out-Null
& $javac -encoding UTF-8 -d $buildDir $sourceFiles
if ($LASTEXITCODE -ne 0) {
    throw "javac 编译失败，退出代码为 $LASTEXITCODE。"
}

Write-Host "编译完成，输出目录为 $buildDir"
