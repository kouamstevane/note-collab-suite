# Script d'arret de tous les services Docker

Write-Host "[STOP] Arret de tous les services..." -ForegroundColor Yellow
Write-Host ""

# Se deplacer dans le dossier docker
Set-Location -Path "$PSScriptRoot\docker"

docker-compose down

if ($LASTEXITCODE -eq 0) {
    Write-Host ""
    Write-Host "[OK] Tous les services sont arretes" -ForegroundColor Green
    Write-Host ""
    Write-Host "INFO: Pour supprimer aussi les volumes (donnees) : docker-compose down -v" -ForegroundColor Cyan
    Write-Host ""
} else {
    Write-Host "[ERREUR] Erreur lors de l'arret" -ForegroundColor Red
    Set-Location -Path $PSScriptRoot
    exit 1
}

# Retour au repertoire racine
Set-Location -Path $PSScriptRoot
