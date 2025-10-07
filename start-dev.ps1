# Script de demarrage en mode DEVELOPPEMENT
# DB + API en Docker, Frontend en mode dev (Vite)

Write-Host "[DEV] Demarrage en mode DEVELOPPEMENT..." -ForegroundColor Cyan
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

# Verifier que Node.js est installe
if (-not (Get-Command node -ErrorAction SilentlyContinue)) {
    Write-Host "[ERREUR] Node.js n'est pas installe" -ForegroundColor Red
    Write-Host "Telechargez-le depuis : https://nodejs.org/" -ForegroundColor Yellow
    exit 1
}

Write-Host "[INFO] Demarrage de la base de donnees et de l'API..." -ForegroundColor Yellow
Write-Host ""

# Se deplacer dans le dossier docker
Set-Location -Path "$PSScriptRoot\docker"

# Demarrer uniquement DB et API
docker-compose up -d db api

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "[OK] DB et API demarres !" -ForegroundColor Green
    Write-Host ""
    
    # Retour au repertoire racine
    Set-Location -Path $PSScriptRoot
    
    Write-Host "[INFO] Demarrage du frontend en mode dev..." -ForegroundColor Yellow
    Write-Host ""
    
    # Verifier si node_modules existe
    if (-not (Test-Path "web-frontend\node_modules")) {
        Write-Host "[INFO] Installation des dependances npm..." -ForegroundColor Yellow
        Set-Location -Path "web-frontend"
        npm install
        Set-Location -Path $PSScriptRoot
    }
    
    Write-Host ""
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host "[OK] Services demarres en mode DEV !" -ForegroundColor Green
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host "API (Spring Boot)       : http://localhost:8080" -ForegroundColor Green
    Write-Host "Swagger UI              : http://localhost:8080/swagger-ui.html" -ForegroundColor Green
    Write-Host "Database (PostgreSQL)   : localhost:5432" -ForegroundColor Green
    Write-Host "" 
    Write-Host "Le frontend va demarrer sur : http://localhost:3000" -ForegroundColor Yellow
    Write-Host "================================================" -ForegroundColor Cyan
    Write-Host ""
    
    # Demarrer le frontend en mode dev
    Set-Location -Path "web-frontend"
    npm run dev
    
} else {
    Write-Host "[ERREUR] Erreur lors du demarrage" -ForegroundColor Red
    Set-Location -Path $PSScriptRoot
    exit 1
}
