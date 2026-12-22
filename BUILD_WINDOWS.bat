@echo off
setlocal
where gradle >nul 2>nul
if errorlevel 1 (
  echo Gradle was not found. Install Gradle 8.x and make sure gradle is on PATH.
  echo Java 17 is required.
  pause
  exit /b 1
)
java -version
if errorlevel 1 exit /b 1
gradle build
if errorlevel 1 (
  echo Build failed. Read the error above.
  pause
  exit /b 1
)
echo Build complete. Check build\libs\worldwarfrontline-2.3.0.jar
pause
