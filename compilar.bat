@echo off
setlocal enabledelayedexpansion
REM Compila el proyecto y crea CSharpLite.jar
cd /d "%~dp0"
if exist bin rmdir /s /q bin
mkdir bin
if exist fuentes.txt del fuentes.txt
for /r src %%f in (*.java) do (
    set "ruta=%%f"
    echo "!ruta:\=/!">> fuentes.txt
)
javac -encoding UTF-8 -cp "lib/java-cup-11b-runtime.jar" -d bin @fuentes.txt
if errorlevel 1 (
    del fuentes.txt
    exit /b 1
)
del fuentes.txt
echo Main-Class: gui.Main> manifest.txt
echo Class-Path: lib/java-cup-11b-runtime.jar>> manifest.txt
jar cfm CSharpLite.jar manifest.txt -C bin .
del manifest.txt
echo Compilado: CSharpLite.jar
