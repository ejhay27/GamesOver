@echo off
setlocal
pushd "%~dp0" || (echo Could not open the game folder. Extract the ZIP first. & pause & exit /b 1)
set "GAMEJAR=%CD%\Meowtail.jar"
if not exist "%GAMEJAR%" set "GAMEJAR=%CD%\Meowtail_Java_v1.3.jar"
if not exist "%GAMEJAR%" (
    echo Game JAR not found. Extract the entire ZIP and keep the JAR beside this launcher.
    pause
    popd
    exit /b 1
)
where java >nul 2>nul
if errorlevel 1 (
    echo Java 17 or newer is required.
    pause
    popd
    exit /b 1
)
java -jar "%GAMEJAR%"
set "RESULT=%ERRORLEVEL%"
if not "%RESULT%"=="0" pause
popd
exit /b %RESULT%
