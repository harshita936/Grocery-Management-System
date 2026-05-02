@echo off
echo ========================================
echo   GroceryPro - Build and Run Script
echo ========================================

REM Create output folders
if not exist "out" mkdir out
if not exist "data" mkdir data

REM Compile all Java files
echo Compiling...
javac -d out -sourcepath src src/grocery/*.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo COMPILE ERROR! Make sure Java JDK is installed.
    echo Download from: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo Compile successful!
echo Starting GroceryPro...
echo.

REM Run the application and catch errors
java -cp out grocery.Main 2>&1

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ========================================
    echo ERROR: App closed with an error above.
    echo Copy the red text and share it for help.
    echo ========================================
)

pause
