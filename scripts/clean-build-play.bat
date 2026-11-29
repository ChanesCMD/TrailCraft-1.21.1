@echo off
rem TrailCraft: stop the running game, do a clean build, then start the game.
rem Use this when the normal launch uses stale classes or resources.
setlocal
cd /d "%~dp0.."
call "%~dp0find-java.bat" || goto :build_failed

rem A running client keeps files in build\ locked, so close it before clean.
if exist "run\trailcraft-game.pid" (
    echo Closing the running TrailCraft client...
    powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop-game.ps1" -PidFile "%CD%\run\trailcraft-game.pid"
)

echo.
echo Clean build...
call .\gradlew.bat clean build
if errorlevel 1 goto :build_failed

if not exist "build\libs" goto :build_failed
dir /b "build\libs\trailcraft-*.jar" >nul 2>&1
if errorlevel 1 goto :build_failed

echo.
echo Build finished. Starting the game...
call "%~dp0play.bat"
exit /b %ERRORLEVEL%

:build_failed
echo.
echo Build failed, the game was not started.
pause
exit /b 1
