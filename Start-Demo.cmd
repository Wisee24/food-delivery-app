@echo off
setlocal
cd /d "%~dp0"
if not defined JAVA_HOME (
  echo Select JDK 21 with JAVA_HOME before starting.
  pause
  exit /b 1
)
set "MVN=%USERPROFILE%\apache-maven-3.9.9\bin\mvn.cmd"
if not exist "%MVN%" set "MVN=%CD%\food-delivery-backend\mvnw.cmd"
if not exist "food-delivery-backend\target\food-delivery-backend-*.jar" (
  pushd food-delivery-backend
  call "%MVN%" -B -ntp package
  if errorlevel 1 goto failed
  popd
)
cd food-delivery-frontend
if not exist dist\index.html (
  if not exist node_modules call npm.cmd ci
  if errorlevel 1 goto failed
  call npm.cmd run build
  if errorlevel 1 goto failed
)
if exist "%LOCALAPPDATA%\FoodDeliveryLab\cloudflared.exe" set "FD_TUNNEL=%LOCALAPPDATA%\FoodDeliveryLab\cloudflared.exe"
echo Keep this window open. Press Ctrl+C to stop. See the private Access.txt for the link.
node demo/share.mjs %*
if not errorlevel 1 exit /b 0
:failed
echo Please check the error above.
pause
exit /b 1
