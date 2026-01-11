# ═══════════════════════════════════════════════════════════════════════════
# Script PowerShell - Démarrage MySQL Docker
# ═══════════════════════════════════════════════════════════════════════════

param(
    [switch]$Clean = $false,
    [switch]$Logs = $false
)

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║        PARKING SYSTEM - MySQL Docker Manager                  ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Vérifier que Docker est installé
try {
    $dockerVersion = docker --version
    Write-Host "✅ Docker détecté: $dockerVersion" -ForegroundColor Green
} catch {
    Write-Host "❌ ERREUR: Docker n'est pas installé ou n'est pas dans le PATH" -ForegroundColor Red
    Write-Host "   Installez Docker Desktop depuis: https://www.docker.com/products/docker-desktop" -ForegroundColor Yellow
    exit 1
}

# Vérifier que Docker est en cours d'exécution
try {
    docker ps | Out-Null
    Write-Host "✅ Docker est en cours d'exécution" -ForegroundColor Green
} catch {
    Write-Host "❌ ERREUR: Docker n'est pas démarré" -ForegroundColor Red
    Write-Host "   Lancez Docker Desktop et réessayez" -ForegroundColor Yellow
    exit 1
}

Write-Host ""

# Option Clean : supprimer le conteneur existant
if ($Clean) {
    Write-Host "🧹 Mode CLEAN activé - Suppression du conteneur existant..." -ForegroundColor Yellow
    docker-compose down -v
    Write-Host "✅ Conteneur et volumes supprimés" -ForegroundColor Green
    Write-Host ""
}

# Vérifier si le conteneur existe déjà
$existingContainer = docker ps -a --filter "name=parking_mysql" --format "{{.Names}}"

if ($existingContainer -eq "parking_mysql") {
    $containerStatus = docker ps --filter "name=parking_mysql" --format "{{.Status}}"
    
    if ($containerStatus) {
        Write-Host "ℹ️  Le conteneur parking_mysql est déjà en cours d'exécution" -ForegroundColor Yellow
        Write-Host "   Status: $containerStatus" -ForegroundColor Gray
    } else {
        Write-Host "🔄 Redémarrage du conteneur parking_mysql..." -ForegroundColor Yellow
        docker start parking_mysql
        Write-Host "✅ Conteneur redémarré" -ForegroundColor Green
    }
} else {
    Write-Host "🚀 Lancement de MySQL via Docker Compose..." -ForegroundColor Yellow
    docker-compose up -d
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✅ MySQL Docker lancé avec succès!" -ForegroundColor Green
    } else {
        Write-Host "❌ ERREUR lors du lancement de Docker Compose" -ForegroundColor Red
        exit 1
    }
}

Write-Host ""
Write-Host "⏳ Attente du démarrage de MySQL (healthcheck)..." -ForegroundColor Yellow

# Attendre que MySQL soit prêt (max 60 secondes)
$maxWait = 60
$waited = 0
$interval = 2

while ($waited -lt $maxWait) {
    $health = docker inspect --format='{{.State.Health.Status}}' parking_mysql 2>$null
    
    if ($health -eq "healthy") {
        Write-Host "✅ MySQL est prêt et opérationnel!" -ForegroundColor Green
        break
    }
    
    Write-Host "   Attente... ($waited secondes)" -ForegroundColor Gray
    Start-Sleep -Seconds $interval
    $waited += $interval
}

if ($waited -ge $maxWait) {
    Write-Host "⚠️  Timeout: MySQL prend plus de temps que prévu" -ForegroundColor Yellow
    Write-Host "   Utilisez -Logs pour voir les logs du conteneur" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║                   INFORMATIONS DE CONNEXION                    ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""
Write-Host "  🔗 Host:          localhost" -ForegroundColor White
Write-Host "  🔌 Port:          3306" -ForegroundColor White
Write-Host "  🗄️  Base:         parking_db" -ForegroundColor White
Write-Host "  👤 Utilisateur:   root" -ForegroundColor White
Write-Host "  🔑 Mot de passe:  0645451929azer" -ForegroundColor White
Write-Host ""
Write-Host "  👤 User (app):    parking_user" -ForegroundColor Gray
Write-Host "  🔑 Password:      parking123" -ForegroundColor Gray
Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║                      COMMANDES UTILES                          ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""
Write-Host "  📊 Voir les logs:           .\docker-start.ps1 -Logs" -ForegroundColor Gray
Write-Host "  🛑 Arrêter MySQL:           .\docker-stop.ps1" -ForegroundColor Gray
Write-Host "  🔄 Redémarrer (clean):      .\docker-start.ps1 -Clean" -ForegroundColor Gray
Write-Host "  💻 Connexion MySQL CLI:     docker exec -it parking_mysql mysql -uroot -p" -ForegroundColor Gray
Write-Host "  📈 État du conteneur:       docker ps" -ForegroundColor Gray
Write-Host ""

# Option Logs : afficher les logs
if ($Logs) {
    Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
    Write-Host "║                      LOGS DOCKER (Ctrl+C pour quitter)        ║" -ForegroundColor Cyan
    Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
    Write-Host ""
    docker logs -f parking_mysql
}

Write-Host "✅ Script terminé - MySQL est prêt à l'emploi!" -ForegroundColor Green
Write-Host ""
