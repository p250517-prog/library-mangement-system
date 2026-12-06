@echo off
if not exist out mkdir out
javac -d out src\library\*.java
if errorlevel 1 (
    echo.
    echo Compilation failed. Check that JDK 17 or newer is installed.
    pause
    exit /b 1
)
java -cp out library.Main
pause
