@echo off
setlocal EnableDelayedExpansion
cd /d "%~dp0"

if not exist bin mkdir bin

echo Compiling Smart Electricity ^& Water Usage Tracker...

if exist sources.txt del sources.txt

(for /r src %%f in (*.java) do (
    set "file=%%f"
    set "file=!file:\=/!"
    echo "!file!"
)) > sources.txt

javac --module-path "lib\javafx-base-25.0.1-win.jar;lib\javafx-graphics-25.0.1-win.jar;lib\javafx-controls-25.0.1-win.jar" --add-modules javafx.controls -cp "lib\*" -d bin @sources.txt

if errorlevel 1 (
    echo Compilation failed!
    del sources.txt
    pause
    exit /b 1
)

del sources.txt

echo Launching Smart Electricity ^& Water Usage Tracker...

java --enable-native-access=ALL-UNNAMED,javafx.graphics --module-path "lib\javafx-base-25.0.1-win.jar;lib\javafx-graphics-25.0.1-win.jar;lib\javafx-controls-25.0.1-win.jar" --add-modules javafx.controls -cp "bin;lib\sqlite-jdbc-3.45.1.0.jar;lib\mysql-connector-j-9.1.0.jar;lib\slf4j-api-2.0.16.jar;lib\slf4j-simple-2.0.16.jar" tracker.MainApp

endlocal