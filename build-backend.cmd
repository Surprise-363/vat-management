@echo off
setlocal
cd /d %~dp0backend
where mvn >nul 2>nul
if %errorlevel%==0 (
  call mvn -DskipTests package
  goto :eof
)
set "MVN=C:\Program Files\JetBrains\IntelliJ IDEA 2026.1.1\plugins\maven\lib\maven3\bin\mvn.cmd"
if exist "%MVN%" (
  call "%MVN%" -DskipTests package
  goto :eof
)
echo Maven not found. Install Maven or update the IDEA Maven path in build-backend.cmd.
exit /b 1