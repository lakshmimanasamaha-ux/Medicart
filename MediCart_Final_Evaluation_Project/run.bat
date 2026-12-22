@echo off
setlocal
cd /d "%~dp0"
echo [1/2] Running JUnit tests...
call mvn clean test
if errorlevel 1 exit /b 1
echo [2/2] Packaging and starting MediCart...
call mvn package
if errorlevel 1 exit /b 1
java -jar target\medicart-final-1.0.0.jar
endlocal
