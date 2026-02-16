param(
    [string]$JdkPath = "C:\Program Files\Eclipse Adoptium\jdk-17.0.18.8-hotspot",
    [string]$AdbPath = "C:\platform-tools\adb.exe",
    [string]$PackageId = "com.example.zerotime"
)

$ErrorActionPreference = "Stop"

if (-not (Test-Path $JdkPath)) {
    throw "JDK path not found: $JdkPath"
}

if (-not (Test-Path $AdbPath)) {
    throw "ADB path not found: $AdbPath"
}

$env:JAVA_HOME = $JdkPath
$env:Path = "$JdkPath\bin;C:\platform-tools;$env:Path"

& ".\gradlew.bat" installDebug
if ($LASTEXITCODE -ne 0) {
    throw "Gradle installDebug failed."
}

& $AdbPath shell monkey -p $PackageId -c android.intent.category.LAUNCHER 1
