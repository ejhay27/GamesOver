@echo off
cd /d "%~dp0"
if not exist build mkdir build
if exist build\meowtail rmdir /s /q build\meowtail
javac --release 17 -encoding UTF-8 -d build src\meowtail\*.java
if errorlevel 1 goto fail
jar --create --file Meowtail.jar --main-class meowtail.Main -C build meowtail
if errorlevel 1 goto fail
echo Build complete.
pause
exit /b 0
:fail
echo Build failed. Check that JDK 17 or newer is installed.
pause
exit /b 1
