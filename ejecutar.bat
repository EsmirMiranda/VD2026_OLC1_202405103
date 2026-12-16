@echo off
REM Abre el IDE de C#Lite (compila primero si hace falta)
cd /d "%~dp0"
if not exist CSharpLite.jar call compilar.bat
java -jar CSharpLite.jar %*
