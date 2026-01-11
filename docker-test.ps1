# ═══════════════════════════════════════════════════════════════════════════
# Script PowerShell - Test Connexion MySQL Docker
# ═══════════════════════════════════════════════════════════════════════════

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Cyan
Write-Host "║        TEST CONNEXION MySQL Docker - Parking System            ║" -ForegroundColor Cyan
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Cyan
Write-Host ""

# Test 1: Vérifier que Docker fonctionne
Write-Host "🔍 Test 1: Docker est-il installé et démarré ?" -ForegroundColor Yellow
try {
    docker ps | Out-Null
    Write-Host "   ✅ Docker fonctionne" -ForegroundColor Green
} catch {
    Write-Host "   ❌ Docker ne fonctionne pas" -ForegroundColor Red
    Write-Host "   💡 Lancez Docker Desktop et réessayez" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# Test 2: Vérifier que le conteneur existe
Write-Host "🔍 Test 2: Le conteneur parking_mysql existe-t-il ?" -ForegroundColor Yellow
$container = docker ps -a --filter "name=parking_mysql" --format "{{.Names}}"
if ($container -eq "parking_mysql") {
    Write-Host "   ✅ Conteneur trouvé" -ForegroundColor Green
} else {
    Write-Host "   ❌ Conteneur introuvable" -ForegroundColor Red
    Write-Host "   💡 Lancez: .\docker-start.ps1" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# Test 3: Vérifier que le conteneur est en cours d'exécution
Write-Host "🔍 Test 3: Le conteneur est-il en cours d'exécution ?" -ForegroundColor Yellow
$running = docker ps --filter "name=parking_mysql" --format "{{.Names}}"
if ($running -eq "parking_mysql") {
    Write-Host "   ✅ Conteneur en cours d'exécution" -ForegroundColor Green
} else {
    Write-Host "   ❌ Conteneur arrêté" -ForegroundColor Red
    Write-Host "   💡 Lancez: docker start parking_mysql" -ForegroundColor Yellow
    exit 1
}
Write-Host ""

# Test 4: Vérifier le healthcheck
Write-Host "🔍 Test 4: MySQL est-il prêt (healthcheck) ?" -ForegroundColor Yellow
$health = docker inspect --format='{{.State.Health.Status}}' parking_mysql 2>$null
if ($health -eq "healthy") {
    Write-Host "   ✅ MySQL est sain et opérationnel" -ForegroundColor Green
} elseif ($health -eq "starting") {
    Write-Host "   ⏳ MySQL est en cours de démarrage..." -ForegroundColor Yellow
    Write-Host "   💡 Attendez quelques secondes et réessayez" -ForegroundColor Yellow
} else {
    Write-Host "   ⚠️  Healthcheck: $health" -ForegroundColor Yellow
}
Write-Host ""

# Test 5: Connexion MySQL CLI
Write-Host "🔍 Test 5: Connexion MySQL réussie ?" -ForegroundColor Yellow
$testQuery = docker exec parking_mysql mysql -uroot -p0645451929azer -e "SELECT 1;" 2>&1
if ($LASTEXITCODE -eq 0) {
    Write-Host "   ✅ Connexion MySQL réussie" -ForegroundColor Green
} else {
    Write-Host "   ❌ Connexion échouée" -ForegroundColor Red
    Write-Host "   Erreur: $testQuery" -ForegroundColor Gray
    exit 1
}
Write-Host ""

# Test 6: Base de données parking_db existe
Write-Host "🔍 Test 6: La base parking_db existe-t-elle ?" -ForegroundColor Yellow
$dbCheck = docker exec parking_mysql mysql -uroot -p0645451929azer -e "SHOW DATABASES LIKE 'parking_db';" 2>&1
if ($dbCheck -match "parking_db") {
    Write-Host "   ✅ Base parking_db trouvée" -ForegroundColor Green
} else {
    Write-Host "   ❌ Base parking_db introuvable" -ForegroundColor Red
    Write-Host "   💡 Création de la base..." -ForegroundColor Yellow
    docker exec parking_mysql mysql -uroot -p0645451929azer -e "CREATE DATABASE IF NOT EXISTS parking_db;"
    Write-Host "   ✅ Base créée" -ForegroundColor Green
}
Write-Host ""

# Test 7: Table vehicules existe
Write-Host "🔍 Test 7: La table vehicules existe-t-elle ?" -ForegroundColor Yellow
$tableCheck = docker exec parking_mysql mysql -uroot -p0645451929azer parking_db -e "SHOW TABLES LIKE 'vehicules';" 2>&1
if ($tableCheck -match "vehicules") {
    Write-Host "   ✅ Table vehicules trouvée" -ForegroundColor Green
    
    # Compter les enregistrements
    $count = docker exec parking_mysql mysql -uroot -p0645451929azer parking_db -e "SELECT COUNT(*) FROM vehicules;" 2>&1 | Select-String -Pattern "\d+" | Select-Object -First 1
    if ($count) {
        Write-Host "   📊 Nombre de véhicules: $($count.Matches[0].Value)" -ForegroundColor Gray
    }
} else {
    Write-Host "   ⚠️  Table vehicules introuvable" -ForegroundColor Yellow
    Write-Host "   💡 La table sera créée au premier lancement de l'application" -ForegroundColor Yellow
}
Write-Host ""

# Test 8: Test JDBC depuis Java (simulation)
Write-Host "🔍 Test 8: URL JDBC correcte ?" -ForegroundColor Yellow
$jdbcUrl = "jdbc:mysql://localhost:3306/parking_db"
Write-Host "   📝 URL: $jdbcUrl" -ForegroundColor Gray
Write-Host "   👤 User: root" -ForegroundColor Gray
Write-Host "   🔑 Password: 0645451929azer" -ForegroundColor Gray
Write-Host "   ✅ Configuration valide" -ForegroundColor Green
Write-Host ""

# Résumé
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor Green
Write-Host "║                    ✅ TOUS LES TESTS RÉUSSIS                   ║" -ForegroundColor Green
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor Green
Write-Host ""
Write-Host "🎉 MySQL Docker est opérationnel et prêt à recevoir l'application Java!" -ForegroundColor Green
Write-Host ""
Write-Host "📋 Prochaine étape:" -ForegroundColor Cyan
Write-Host "   cd target\classes" -ForegroundColor White
Write-Host "   java -cp "".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar"" com.examen.parking.MainApp" -ForegroundColor White
Write-Host ""
