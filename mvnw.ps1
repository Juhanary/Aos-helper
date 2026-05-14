# Apache Maven Wrapper PowerShell startup script, version 3.3.2

$ErrorActionPreference = "Stop"
if ($env:MVNW_VERBOSE -eq "true") { $VerbosePreference = "Continue" }

# read maven-wrapper.properties
$propsFile = "$PSScriptRoot/.mvn/wrapper/maven-wrapper.properties"
if (-not (Test-Path $propsFile)) {
    Write-Error "Missing maven-wrapper.properties"
    exit 1
}
$lines = Get-Content $propsFile
$props = @{}
foreach ($line in $lines) {
    if ($line -match '^\s*([^#].*?)=(.*)$') {
        $props[$matches[1].Trim()] = $matches[2].Trim()
    }
}
$distributionUrl = $props["distributionUrl"]
if (-not $distributionUrl) {
    Write-Error "distributionUrl missing from maven-wrapper.properties"
    exit 1
}

$mvnDirName = ([System.IO.Path]::GetFileNameWithoutExtension($distributionUrl)) -replace '-bin', ''
$mvnHome = "$env:USERPROFILE/.m2/wrapper/dists/$mvnDirName"
$mvnBin = "$mvnHome/bin/mvn.cmd"

if (-not (Test-Path $mvnBin)) {
    Write-Verbose "Downloading Maven from $distributionUrl"
    $zipPath = "$env:TEMP/$mvnDirName.zip"
    Invoke-WebRequest -Uri $distributionUrl -OutFile $zipPath
    Expand-Archive -Path $zipPath -DestinationPath "$env:USERPROFILE/.m2/wrapper/dists" -Force
    Remove-Item $zipPath
}

if (-not (Test-Path $mvnBin)) {
    Write-Error "Could not find Maven at $mvnBin"
    exit 1
}

Write-Output "MVN_CMD=$mvnBin"
