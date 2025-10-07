# Script de demarrage en mode PRODUCTION
# Tous les services sont Dockerises (db, api, web)

Write-Host "[PROD] Demarrage en mode PRODUCTION..." -ForegroundColor Cyan
Write-Host ""

# Verifier que Docker est accessible
if (-not (Get-Command docker -ErrorAction SilentlyContinue)) {
    Write-Host "[ERREUR] Docker n'est pas installe ou n'est pas dans le PATH" -ForegroundColor Red
    exit 1
}

# Verifier que Docker est demarre
$null = docker info 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERREUR] Docker n'est pas demarre. Lancez Docker Desktop et reessayez." -ForegroundColor Red
    exit 1
}

Write-Host "[INFO] Construction et demarrage des conteneurs..." -ForegroundColor Yellow
Write-Host ""

# Se deplacer dans le dossier docker
Set-Location -Path "$PSScriptRoot\docker"

# Demarrer tous les services
docker-compose up -d --build

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "[OK] Services demarres avec succes !" -ForegroundColor Green
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host "Frontend (React + Nginx): http://localhost:8081" -ForegroundColor Green
    Write-Host "API (Spring Boot)       : http://localhost:8080" -ForegroundColor Green
    Write-Host "Swagger UI              : http://localhost:8080/swagger-ui.html" -ForegroundColor Green
    Write-Host "Database (PostgreSQL)   : localhost:5432" -ForegroundColor Green
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "Pour voir les logs  : docker-compose logs -f" -ForegroundColor Yellow
    Write-Host "Pour voir le status : docker-compose ps" -ForegroundColor Yellow
    Write-Host "Pour arreter        : .\stop.ps1" -ForegroundColor Yellow
    Write-Host ""
} else {
    Write-Host "[ERREUR] Erreur lors du demarrage" -ForegroundColor Red
    exit 1
}

# Retour au repertoire racine
Set-Location -Path $PSScriptRoot
