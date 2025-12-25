Write-Host "================================" -ForegroundColor Cyan
Write-Host "Crypto ETL System Deployment" -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""


Write-Host "Checking Docker status..." -ForegroundColor Yellow
$dockerRunning = $false
try {
    docker ps 2>&1 | Out-Null
    $dockerRunning = $true
    Write-Host "✓ Docker is running" -ForegroundColor Green
} catch {
    Write-Host "✗ Docker Desktop is not running" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please start Docker Desktop and run this script again." -ForegroundColor Yellow
    Write-Host "Press any key to exit..."
    $null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
    exit 1
}

Write-Host ""
Write-Host "Starting deployment..." -ForegroundColor Yellow
Write-Host ""


Write-Host "Building and starting containers (this may take a few minutes)..." -ForegroundColor Yellow
docker-compose up --build -d

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "================================" -ForegroundColor Green
    Write-Host "✓ Deployment Successful!" -ForegroundColor Green
    Write-Host "================================" -ForegroundColor Green
    Write-Host ""
    Write-Host "Your application is starting up..." -ForegroundColor Cyan
    Write-Host "Please wait 1-2 minutes for all services to initialize." -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Access your application:" -ForegroundColor Yellow
    Write-Host "  • Swagger UI:  http://localhost:8080/swagger-ui.html" -ForegroundColor White
    Write-Host "  • Health Check: http://localhost:8080/actuator/health" -ForegroundColor White
    Write-Host "  • API Docs:     http://localhost:8080/api-docs" -ForegroundColor White
    Write-Host ""
    Write-Host "View logs:" -ForegroundColor Yellow
    Write-Host "  docker-compose logs -f app" -ForegroundColor White
    Write-Host ""
    Write-Host "Stop application:" -ForegroundColor Yellow
    Write-Host "  docker-compose down" -ForegroundColor White
    Write-Host ""
    
 
    Write-Host "Waiting 30 seconds before checking health..." -ForegroundColor Yellow
    Start-Sleep -Seconds 30
    
    Write-Host "Checking application health..." -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri "http://localhost:8080/actuator/health" -TimeoutSec 5 -ErrorAction SilentlyContinue
        if ($response.StatusCode -eq 200) {
            Write-Host "✓ Application is healthy and ready!" -ForegroundColor Green
        }
    } catch {
        Write-Host "⚠ Application is still starting up. Please wait another minute." -ForegroundColor Yellow
    }
} else {
    Write-Host ""
    Write-Host "✗ Deployment failed" -ForegroundColor Red
    Write-Host "Check the error messages above." -ForegroundColor Yellow
}

Write-Host ""
Write-Host "Press any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
