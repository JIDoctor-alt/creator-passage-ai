# Local JDK / Maven environment (PowerShell)
# Usage from project root:  . .\scripts\dev-env.ps1

$ErrorActionPreference = "Stop"

$script:ProjectRoot = Split-Path -Parent $PSScriptRoot

$env:JAVA_HOME = "D:\work\jdk21"
$env:MAVEN_HOME = "D:\work\apache-maven-3.9.9-bin\apache-maven-3.9.9"
$env:MAVEN_LOCAL_REPO = "D:\work\reposotiory"
$env:MAVEN_SETTINGS = Join-Path $PSScriptRoot "maven-settings.xml"

if (-not (Test-Path $env:JAVA_HOME)) {
    Write-Warning "JAVA_HOME not found: $($env:JAVA_HOME)"
}
if (-not (Test-Path $env:MAVEN_HOME)) {
    Write-Warning "MAVEN_HOME not found: $($env:MAVEN_HOME)"
}
if (-not (Test-Path $env:MAVEN_LOCAL_REPO)) {
    New-Item -ItemType Directory -Path $env:MAVEN_LOCAL_REPO -Force | Out-Null
    Write-Host "Created local repo: $($env:MAVEN_LOCAL_REPO)"
}

$env:Path = "$env:JAVA_HOME\bin;$env:MAVEN_HOME\bin;" + $env:Path

function mvnw {
    param([Parameter(ValueFromRemainingArguments = $true)][string[]]$Args)
    & mvn -s $env:MAVEN_SETTINGS @Args
}

Write-Host "JAVA_HOME  = $env:JAVA_HOME"
Write-Host "MAVEN_HOME = $env:MAVEN_HOME"
Write-Host "Local repo = $env:MAVEN_LOCAL_REPO"
Write-Host ""
Write-Host "Version check:"
java -version
mvn -version
