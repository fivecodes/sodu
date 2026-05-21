param(
    [string]$AvdName = "Sudoku_API_34",
    [switch]$SkipBuild,
    [switch]$StartEmulator
)

$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdkRoot = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$javaHome = "C:\Program Files\Android\Android Studio\jbr"
$adb = Join-Path $sdkRoot "platform-tools\adb.exe"
$emulator = Join-Path $sdkRoot "emulator\emulator.exe"
$apkPath = Join-Path $projectRoot "app\build\outputs\apk\debug\app-debug.apk"
$packageName = "com.openclaw.sudoku"
$activityName = "com.openclaw.sudoku.MainActivity"

if (-not (Test-Path $javaHome)) {
    throw "Android Studio JBR not found: $javaHome"
}

if (-not (Test-Path $adb)) {
    throw "adb not found: $adb"
}

$env:JAVA_HOME = $javaHome
$env:ANDROID_SDK_ROOT = $sdkRoot

if (-not $SkipBuild) {
    Write-Host "Building debug APK..."
    & (Join-Path $projectRoot "gradlew.bat") assembleDebug --console=plain
}

if (-not (Test-Path $apkPath)) {
    throw "APK not found: $apkPath"
}

$deviceLine = & $adb devices | Select-String "emulator-.*device"
if (-not $deviceLine -and $StartEmulator) {
    if (-not (Test-Path $emulator)) {
        throw "Emulator binary not found: $emulator"
    }

    Write-Host "Starting emulator $AvdName..."
    Start-Process -FilePath $emulator -ArgumentList "@$AvdName","-no-snapshot","-no-boot-anim","-no-audio","-gpu","swiftshader_indirect","-no-window" -WindowStyle Hidden
}

Write-Host "Waiting for device..."
& $adb wait-for-device

$deadline = (Get-Date).AddMinutes(8)
do {
    Start-Sleep -Seconds 5
    $boot = (& $adb shell getprop sys.boot_completed 2>$null).Trim()
} while ($boot -ne "1" -and (Get-Date) -lt $deadline)

if ($boot -ne "1") {
    throw "Android device did not finish booting in time."
}

Write-Host "Installing APK..."
& $adb install -r $apkPath

Write-Host "Launching app..."
& $adb shell am start -W -n "$packageName/$activityName"

Write-Host "Done."
