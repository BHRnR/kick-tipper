# Kicktipp Prediction Bot - PowerShell Start Script

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "   Kicktipp Prediction Bot - V1.0" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check Maven installation
try {
    mvn --version | Out-Null
    Write-Host "Maven found" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Maven is not installed!" -ForegroundColor Red
    Write-Host "Download at: https://maven.apache.org/download.cgi" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

# Check Java installation
try {
    java -version 2>&1 | Out-Null
    Write-Host "Java found" -ForegroundColor Green
} catch {
    Write-Host "ERROR: Java is not installed!" -ForegroundColor Red
    Write-Host "Download at: https://www.oracle.com/java/technologies/downloads/" -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""

# Compile
Write-Host "[1/2] Compiling project..." -ForegroundColor Yellow
$compileOutput = mvn clean compile -q 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "ERROR: Compilation failed!" -ForegroundColor Red
    Write-Host $compileOutput
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host "Compilation successful" -ForegroundColor Green

Write-Host ""
Write-Host "[2/2] Starting bot..." -ForegroundColor Yellow
Write-Host ""

# Start bot
mvn exec:java -Dexec.mainClass="org.example.Main"

Write-Host ""
Read-Host "Press Enter to exit"


