[CmdletBinding()]
param(
    [Parameter(Mandatory)][string]$Serial,
    [ValidateSet('en-US','hi-IN')][string]$Locale = 'en-US',
    [ValidateSet('01-welcome','02-home','03-jaap','04-sankalp','05-progress','06-history','07-reminders','08-audio')]
    [string]$Screen,
    [string]$AdbPath,
    [string]$ApkPath,
    [switch]$Launch
)
$ErrorActionPreference = 'Stop'
if (!$AdbPath) {
    $sdk = $env:ANDROID_HOME
    if (!$sdk) { $sdk = Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
    $candidate = Join-Path $sdk 'platform-tools\adb.exe'
    $AdbPath = if (Test-Path -LiteralPath $candidate) { $candidate } else { (Get-Command adb.exe).Source }
}
function Invoke-DeviceAdb {
    & $AdbPath -s $Serial @args
    if ($LASTEXITCODE -ne 0) { throw "ADB command failed on $Serial" }
}
if ((Invoke-DeviceAdb get-state | Out-String).Trim() -ne 'device') { throw 'Select an online device.' }
if ($ApkPath) {
    if ($Serial -notmatch '^emulator-\d+$') { throw 'Use a disposable emulator for script-driven debug APK installs.' }
    Invoke-DeviceAdb install -r (Resolve-Path -LiteralPath $ApkPath).Path
    $Launch = $true
}
if ($Launch) {
    Invoke-DeviceAdb shell am start -n 'com.skysoftsolutions.localaiapp/.MainActivity'
}
$screens = [ordered]@{
    '01-welcome' = 'Welcome/onboarding before tapping Skip or Start'
    '02-home' = 'Home dashboard'
    '03-jaap' = 'Digital mala / Jaap counter'
    '04-sankalp' = 'Daily Sankalp'
    '05-progress' = 'Progress / Analytics'
    '06-history' = 'Jaap History'
    '07-reminders' = 'Daily Reminders'
    '08-audio' = 'Radha Naam playback controls'
}
$destination = Join-Path $PSScriptRoot "../screenshots/original/$Locale"
New-Item -ItemType Directory -Path $destination -Force | Out-Null
foreach ($screenId in $(if ($Screen) { $Screen } else { $screens.Keys })) {
    if (!$Screen) {
        $answer = Read-Host "Open $($screens[$screenId]) in $Locale. Press Enter to capture or type skip"
        if ($answer -eq 'skip') { continue }
    }
    $activity = Invoke-DeviceAdb shell dumpsys activity activities | Select-String 'mResumedActivity|topResumedActivity'
    if (!($activity -match 'com\.skysoftsolutions\.localaiapp/')) {
        throw 'Bring Radhe Radhe to the foreground before capturing.'
    }
    $process = [Diagnostics.Process]::new()
    $process.StartInfo.FileName = $AdbPath
    $process.StartInfo.Arguments = "-s `"$Serial`" exec-out screencap -p"
    $process.StartInfo.UseShellExecute = $false
    $process.StartInfo.RedirectStandardOutput = $true
    $bytes = [IO.MemoryStream]::new()
    try {
        [void]$process.Start()
        $process.StandardOutput.BaseStream.CopyTo($bytes)
        $process.WaitForExit()
        $data = $bytes.ToArray()
        if ($process.ExitCode -ne 0 -or $data.Length -lt 24 -or
            [BitConverter]::ToString($data, 0, 8) -ne '89-50-4E-47-0D-0A-1A-0A') {
            throw 'ADB did not return a valid PNG header.'
        }
        $path = Join-Path $destination "$screenId.png"
        [IO.File]::WriteAllBytes([IO.Path]::GetFullPath($path), $data)
        Write-Output $path
    } finally {
        $bytes.Dispose()
        $process.Dispose()
    }
}
