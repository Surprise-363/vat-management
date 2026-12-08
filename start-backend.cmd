@echo off
setlocal
cd /d %~dp0
if not exist db-config.cmd (
  echo db-config.cmd not found. Copy db-config.sample.cmd and fill in the MySQL settings.
  exit /b 1
)
call db-config.cmd
if not exist backend\target\vat-management-1.0.0.jar (
  call build-backend.cmd
  if errorlevel 1 exit /b 1
)
cd backend
java -jar target\vat-management-1.0.0.jar