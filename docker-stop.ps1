# ═══════════════════════════════════════════════════════════════════════════
# Script PowerShell - Arrêt MySQL Docker
# ═══════════════════════════════════════════════════════════════════════════

param(
    [switch]$Remove = $false
)

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║        PARKING SYSTEM - Arrêt MySQL Docker                     ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Vérifier si le conteneur existe
$existingContainer = docker ps -a --filter "name=parking_mysql" --format "{{.Names}}"

if ($existingContainer -ne "parking_mysql") {
    Write-Host "ℹ️  Aucun conteneur parking_mysql trouvé" -ForegroundColor Yellow
    Write-Host ""
    exit 0
}

if ($Remove) {
    Write-Host "🗑️  Arrêt et suppression du conteneur (les données seront conservées dans le volume)..." -ForegroundColor Yellow
    docker-compose down
    Write-Host "✅ Conteneur arrêté et supprimé" -ForegroundColor Green
} else {
    Write-Host "🛑 Arrêt du conteneur parking_mysql..." -ForegroundColor Yellow
    docker stop parking_mysql
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ MySQL Docker arrêté avec succès!" -ForegroundColor Green
    } else {
        Write-Host "❌ ERREUR lors de l'arrêt" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║                      INFORMATIONS                              ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

if ($Remove) {
    Write-Host "  📦 Conteneur supprimé" -ForegroundColor White
    Write-Host "  💾 Données MySQL conservées dans le volume 'mysql_data'" -ForegroundColor White
    Write-Host ""
    Write-Host "  🔄 Pour redémarrer:  .\docker-start.ps1" -ForegroundColor Gray
    Write-Host "  🗑️  Pour tout effacer: .\docker-start.ps1 -Clean" -ForegroundColor Gray
} else {
    Write-Host "  🛑 Conteneur arrêté (existe toujours)" -ForegroundColor White
    Write-Host "  💾 Données MySQL intactes" -ForegroundColor White
    Write-Host ""
    Write-Host "  🔄 Pour redémarrer:  .\docker-start.ps1" -ForegroundColor Gray
    Write-Host "  🗑️  Pour supprimer:   .\docker-stop.ps1 -Remove" -ForegroundColor Gray
}

Write-Host ""
Write-Host "✅ Script terminé" -ForegroundColor Green
Write-Host ""
