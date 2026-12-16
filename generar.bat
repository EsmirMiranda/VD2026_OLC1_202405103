@echo off
REM Genera el analizador lexico (JFlex) y sintactico (CUP) de C#Lite
cd /d "%~dp0"
echo Generando Lexer.java con JFlex...
java -cp "lib\jflex-1.9.1.jar;lib\java-cup-11b-runtime.jar" jflex.Main -d src\analizadores src\analizadores\Lexer.jflex || exit /b 1
echo Generando Parser.java y sym.java con CUP...
java -cp "lib\java-cup-11b.jar" java_cup.Main -destdir src\analizadores -parser Parser -symbols sym src\analizadores\Parser.cup || exit /b 1
echo Listo.
