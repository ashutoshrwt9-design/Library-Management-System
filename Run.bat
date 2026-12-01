@echo off
cd /d "%~dp0"
java -cp ".;mysql-connector-j-26.10.0.jar" LibraryManagement
pause