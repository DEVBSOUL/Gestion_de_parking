# ============================================================
# Script PowerShell de Test Hibernate - Version Simple
# ============================================================

Write-Host ""
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host "  TEST HIBERNATE ORM - Parking Application" -ForegroundColor Cyan
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

# Définir les chemins
$PROJECT_DIR = "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking"
$M2_REPO = "$env:USERPROFILE\.m2\repository"

Write-Host "[1/2] Compilation du projet..." -ForegroundColor Yellow
Set-Location $PROJECT_DIR
mvn clean compile -q
if ($LASTEXITCODE -ne 0) {
    Write-Host "❌ ERREUR: Compilation échouée" -ForegroundColor Red
    exit 1
}
Write-Host "✅ Compilation réussie" -ForegroundColor Green
Write-Host ""

Write-Host "[2/2] Exécution via Maven (gère automatiquement le classpath Hibernate)..." -ForegroundColor Yellow
Write-Host "============================================================" -ForegroundColor Cyan
mvn exec:java -Dexec.mainClass="com.examen.parking.demo.HibernateDemo" -q
Write-Host "============================================================" -ForegroundColor Cyan
Write-Host ""

if ($LASTEXITCODE -eq 0) {
    Write-Host "✅ Test Hibernate terminé avec succès!" -ForegroundColor Green
} else {
    Write-Host "❌ ERREUR lors de l'exécution" -ForegroundColor Red
}

Write-Host ""
Read-Host "Appuyez sur Entrée pour continuer..."
