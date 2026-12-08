@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
if exist "target\abac-policy-engine-1.1.0-all.jar" goto run
where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven 3.8.6+ and JDK 17+ are required. Install them and run: mvn clean verify
  exit /b 1
)
call mvn -B -ntp verify
if errorlevel 1 exit /b 1
:run
java -Dfile.encoding=UTF-8 -jar "target\abac-policy-engine-1.1.0-all.jar" %*
exit /b %errorlevel%
