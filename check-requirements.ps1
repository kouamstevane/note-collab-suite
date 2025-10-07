# Script de verification des prerequis

Write-Host "[CHECK] Verification des prerequis pour Docker..." -ForegroundColor Cyan
Write-Host ""

$allGood = $true

# Verifier Docker
Write-Host "1. Verification de Docker..." -ForegroundColor Yellow
if (Get-Command docker -ErrorAction SilentlyContinue) {
    $dockerVersion = docker --version
    Write-Host "   [OK] Docker installe : $dockerVersion" -ForegroundColor Green
    
    # Verifier que Docker est demarre
    $null = docker info 2>&1
    if ($LASTEXITCODE -eq 0) {
        Write-Host "   [OK] Docker est demarre" -ForegroundColor Green
    } else {
        Write-Host "   [ERREUR] Docker n'est pas demarre" -ForegroundColor Red
        Write-Host "   --> Lancez Docker Desktop" -ForegroundColor Yellow
        $allGood = $false
    }
} else {
    Write-Host "   [ERREUR] Docker n'est pas installe" -ForegroundColor Red
    Write-Host "   --> Telechargez Docker Desktop : https://www.docker.com/products/docker-desktop" -ForegroundColor Yellow
    $allGood = $false
}

Write-Host ""

# Verifier Docker Compose
Write-Host "2. Verification de Docker Compose..." -ForegroundColor Yellow
if (Get-Command docker-compose -ErrorAction SilentlyContinue) {
    $composeVersion = docker-compose --version
    Write-Host "   [OK] Docker Compose installe : $composeVersion" -ForegroundColor Green
} else {
    Write-Host "   [ERREUR] Docker Compose n'est pas installe" -ForegroundColor Red
    Write-Host "   --> Docker Compose est inclus dans Docker Desktop" -ForegroundColor Yellow
    $allGood = $false
}

Write-Host ""

# Verifier Node.js (pour mode dev)
Write-Host "3. Verification de Node.js (optionnel, pour mode dev)..." -ForegroundColor Yellow
if (Get-Command node -ErrorAction SilentlyContinue) {
    $nodeVersion = node --version
    Write-Host "   [OK] Node.js installe : $nodeVersion" -ForegroundColor Green
} else {
    Write-Host "   [WARNING] Node.js n'est pas installe" -ForegroundColor Yellow
    Write-Host "   --> Necessaire uniquement pour le mode dev" -ForegroundColor Cyan
    Write-Host "   --> Telechargez depuis : https://nodejs.org/" -ForegroundColor Cyan
}

Write-Host ""

# Verifier les ports
Write-Host "4. Verification des ports..." -ForegroundColor Yellow

$ports = @(5432, 8080, 8081)
$portsOk = $true

foreach ($port in $ports) {
    $connection = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($connection) {
        Write-Host "   [ERREUR] Port $port deja utilise" -ForegroundColor Red
        $portsOk = $false
    } else {
        Write-Host "   [OK] Port $port disponible" -ForegroundColor Green
    }
}

if (-not $portsOk) {
    Write-Host ""
    Write-Host "   --> Pour liberer un port : netstat -ano | findstr :<PORT>" -ForegroundColor Yellow
    Write-Host "   --> Puis : taskkill /PID <PID> /F" -ForegroundColor Yellow
    $allGood = $false
}

Write-Host ""
Write-Host "================================================" -ForegroundColor Cyan

if ($allGood -and $portsOk) {
    Write-Host "[OK] Tous les prerequis sont remplis !" -ForegroundColor Green
    Write-Host ""
    Write-Host "Vous pouvez demarrer l'application :" -ForegroundColor Cyan
    Write-Host "   - Mode production : .\start-prod.ps1" -ForegroundColor White
    Write-Host "   - Mode dev        : .\start-dev.ps1" -ForegroundColor White
} else {
    Write-Host "[ERREUR] Certains prerequis manquent" -ForegroundColor Red
    Write-Host "--> Corrigez les problemes ci-dessus avant de continuer" -ForegroundColor Yellow
}

Write-Host "================================================" -ForegroundColor Cyan
Write-Host ""
