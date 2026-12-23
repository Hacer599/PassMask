@echo off
call "%~dp0..\..\gradlew.bat" %*
exit /b %errorlevel%
