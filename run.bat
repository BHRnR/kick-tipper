@echo off
REM Kicktipp Prediction Bot - Windows Start Script

echo.
echo ========================================
echo    Kicktipp Prediction Bot - V1.0
echo ========================================
echo.

REM Check Maven installation
mvn --version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Maven is not installed!
    echo Download at: https://maven.apache.org/download.cgi
    pause
    exit /b 1
)

REM Check Java installation
java -version >nul 2>&1
if errorlevel 1 (
    echo ERROR: Java is not installed!
    echo Download at: https://www.oracle.com/java/technologies/downloads/
    pause
    exit /b 1
)

echo Maven and Java found
echo.

REM Compile
echo [1/2] Compiling project...
mvn clean compile -q
if errorlevel 1 (
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)
echo Compilation successful

echo.
echo [2/2] Starting bot...
echo.

REM Start bot
mvn exec:java -Dexec.mainClass="org.example.Main"

echo.
pause


