$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
$jdk = Get-Command java.exe -ErrorAction SilentlyContinue
if (-not $jdk -and -not $env:JAVA_HOME) { throw 'Install JDK 17 and set JAVA_HOME first.' }
if ($env:JAVA_HOME) { $env:Path = "$env:JAVA_HOME\bin;$env:Path" }
& java.exe -version
if ($LASTEXITCODE -ne 0) { throw 'Java could not start.' }
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { Join-Path $env:LOCALAPPDATA 'Android\Sdk' }
$tools = Join-Path $sdk 'cmdline-tools\latest'
$manager = Join-Path $tools 'bin\sdkmanager.bat'
$cache = Join-Path $env:LOCALAPPDATA 'MeowtailBuild'
New-Item -ItemType Directory -Force -Path $cache,$sdk | Out-Null
function Download($url, $file) {
    Write-Host "Downloading $url"
    Invoke-WebRequest -UseBasicParsing -Uri $url -OutFile $file
}
function CheckHash($file, $expected) {
    if ((Get-FileHash -Algorithm SHA256 $file).Hash -ne $expected.Trim()) { throw "SHA256 mismatch: $file" }
}
if (-not (Test-Path $manager)) {
    $archive = Join-Path $cache 'android-tools.zip'
    Download 'https://dl.google.com/android/repository/commandlinetools-win-15859902_latest.zip' $archive
    CheckHash $archive '90ae805d20434428bffcb699c290860f19bb5f66a67e6b330067e3de801fb04a'
    $temp = Join-Path $cache 'unpacked-android'
    Expand-Archive -Path $archive -DestinationPath $temp -Force
    New-Item -ItemType Directory -Force -Path $tools | Out-Null
    Copy-Item -Path (Join-Path $temp 'cmdline-tools\*') -Destination $tools -Recurse -Force
}
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk
Write-Host 'Review the Android SDK licenses. Accept only if you agree.'
& $manager "--sdk_root=$sdk" --licenses
if ($LASTEXITCODE -ne 0) { throw 'SDK license step failed.' }
& $manager "--sdk_root=$sdk" 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'
if ($LASTEXITCODE -ne 0) { throw 'SDK installation failed.' }
$gradle = Join-Path $cache 'gradle-8.9\bin\gradle.bat'
if (-not (Test-Path $gradle)) {
    $archive = Join-Path $cache 'gradle-8.9-bin.zip'
    $hash = Join-Path $cache 'gradle-8.9-bin.zip.sha256'
    Download 'https://services.gradle.org/distributions/gradle-8.9-bin.zip.sha256' $hash
    Download 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' $archive
    CheckHash $archive (Get-Content $hash -Raw)
    Expand-Archive -Path $archive -DestinationPath $cache -Force
}
# Limit concurrent work on low-memory laptops.
& $gradle --no-daemon --max-workers=2 assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle build failed. Review the error above.' }
$apk = Join-Path $PSScriptRoot 'app\build\outputs\apk\debug\app-debug.apk'
if (-not (Test-Path $apk)) { throw 'Build finished but APK was not found.' }
Copy-Item $apk (Join-Path $PSScriptRoot 'Meowtail 1.7.0.apk') -Force
Write-Host 'Built Meowtail 1.7.0.apk (debug-signed).'
