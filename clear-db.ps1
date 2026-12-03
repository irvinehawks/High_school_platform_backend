# Simple script to clear all database records via H2 Console
# This script provides instructions and a simple way to execute SQL

Write-Host "================================================" -ForegroundColor Cyan
Write-Host "Clear Database Data - H2 Console Method" -ForegroundColor Cyan
Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "This script will help you clear all data from your H2 database." -ForegroundColor Yellow
Write-Host "Tables and schema will be preserved, only records will be deleted." -ForegroundColor Yellow
Write-Host ""

Write-Host "STEP 1: Make sure your backend is running" -ForegroundColor Cyan
Write-Host "        (The backend needs to be running to access H2 Console)" -ForegroundColor Gray
Write-Host ""

$response = Read-Host "Is your backend running? (yes/no)"
if ($response -ne "yes" -and $response -ne "y") {
    Write-Host ""
    Write-Host "Please start your backend first, then run this script again." -ForegroundColor Yellow
    Write-Host "You can start it with: ./mvnw spring-boot:run" -ForegroundColor Gray
    exit
}

Write-Host ""
Write-Host "STEP 2: Open H2 Console in your browser" -ForegroundColor Cyan
Write-Host "        URL: http://localhost:8080/h2-console" -ForegroundColor Green
Write-Host ""

Write-Host "STEP 3: Connect to the database with these settings:" -ForegroundColor Cyan
Write-Host "        JDBC URL: jdbc:h2:file:./data/siyansundu_db" -ForegroundColor Green
Write-Host "        Username: sa" -ForegroundColor Green
Write-Host "        Password: password" -ForegroundColor Green
Write-Host ""

Write-Host "STEP 4: Copy and paste the SQL commands below:" -ForegroundColor Cyan
Write-Host ""

# Read and display SQL file
$sqlFile = ".\clear-db-data.sql"
if (Test-Path $sqlFile) {
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host "SQL Commands to Execute:" -ForegroundColor Yellow
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host ""
    Get-Content $sqlFile | Write-Host
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Yellow
    Write-Host ""
    
    # Option to copy to clipboard
    $copyToClipboard = Read-Host "Copy SQL commands to clipboard? (yes/no)"
    if ($copyToClipboard -eq "yes" -or $copyToClipboard -eq "y") {
        Get-Content $sqlFile | Set-Clipboard
        Write-Host "SQL commands copied to clipboard!" -ForegroundColor Green
        Write-Host "You can now paste them in H2 Console." -ForegroundColor Green
    }
}
else {
    Write-Host "ERROR: SQL file not found: $sqlFile" -ForegroundColor Red
    Write-Host "Please make sure clear-db-data.sql exists." -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "STEP 5: Click 'Run' in H2 Console to execute the SQL" -ForegroundColor Cyan
Write-Host ""
Write-Host "Done! Your database will be cleared and ready for fresh data." -ForegroundColor Green
Write-Host ""

