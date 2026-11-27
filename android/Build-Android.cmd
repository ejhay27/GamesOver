@echo off
setlocal
cd /d "%~dp0"
if not defined ANDROID_HOME set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "ANDROID_SDK_ROOT=%ANDROID_HOME%"
set "GRADLE_EXE=%LOCALAPPDATA%\MeowtailBuild\gradle-8.9\bin\gradle.bat"
if not exist "%ANDROID_HOME%\platforms\android-35\android.jar" (
  echo SDK Platform 35 not found. Use Setup-Android.cmd first.
  pause
  exit /b 1
)
if not exist "%GRADLE_EXE%" (
  echo Cached Gradle 8.9 not found. Use Setup-Android.cmd first.
  pause
  exit /b 1
)
call "%GRADLE_EXE%" --no-daemon --max-workers=2 assembleDebug
if errorlevel 1 (
  echo Build failed. Review the output above.
  pause
  exit /b 1
)
copy /y "app\build\outputs\apk\debug\app-debug.apk" "Meowtail 1.7.0.apk" >nul
if errorlevel 1 (
  echo Could not copy the APK.
  pause
  exit /b 1
)
echo Built Meowtail 1.7.0.apk (debug-signed).
pause
