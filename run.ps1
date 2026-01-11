# ╔════════════════════════════════════════════════════════════════╗
# ║           Script de Lancement - Parking Application           ║
# ╚════════════════════════════════════════════════════════════════╝

param(
    [switch]$Clean,      # Recompiler depuis zéro
    [switch]$NoCompile   # Ne pas compiler, juste lancer
)

# Couleurs
$ErrorColor = "Red"
$SuccessColor = "Green"
$InfoColor = "Cyan"
$WarningColor = "Yellow"

# Détection automatique du répertoire du projet
$ProjectRoot = Split-Path -Parent $MyInvocation.MyCommand.Path
Set-Location $ProjectRoot

Write-Host ""
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor $InfoColor
Write-Host "║              🚀 Parking Application - Launcher                 ║" -ForegroundColor $InfoColor
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor $InfoColor
Write-Host ""
Write-Host "📁 Projet: $ProjectRoot" -ForegroundColor Gray
Write-Host ""

# Vérifier que Maven est installé
try {
    mvn -version | Out-Null
    Write-Host "✅ Maven détecté" -ForegroundColor $SuccessColor
} catch {
    Write-Host "❌ Maven n'est pas installé ou n'est pas dans le PATH" -ForegroundColor $ErrorColor
    Write-Host "💡 Installez Maven: https://maven.apache.org/download.cgi" -ForegroundColor $WarningColor
    exit 1
}

# Vérifier que Java est installé
try {
    java -version 2>&1 | Out-Null
    Write-Host "✅ Java détecté" -ForegroundColor $SuccessColor
} catch {
    Write-Host "❌ Java n'est pas installé ou n'est pas dans le PATH" -ForegroundColor $ErrorColor
    exit 1
}

Write-Host ""

# Compilation
if (-not $NoCompile) {
    if ($Clean) {
        Write-Host "🔨 Compilation propre (clean compile)..." -ForegroundColor $InfoColor
        mvn clean compile -q
    } else {
        # Vérifier si les classes existent
        $classesExist = Test-Path "target\classes\com\examen\parking\MainApp.class"
        
        if (-not $classesExist) {
            Write-Host "🔨 Compilation nécessaire..." -ForegroundColor $InfoColor
            mvn compile -q
        } else {
            Write-Host "⚡ Classes déjà compilées (utilisez -Clean pour recompiler)" -ForegroundColor $WarningColor
        }
    }
    
    if ($LASTEXITCODE -ne 0) {
        Write-Host ""
        Write-Host "❌ Erreur de compilation" -ForegroundColor $ErrorColor
        Write-Host "💡 Exécutez: mvn compile" -ForegroundColor $WarningColor
        exit 1
    }
    
    Write-Host "✅ Compilation réussie" -ForegroundColor $SuccessColor
    Write-Host ""
}

# Vérifier MySQL
Write-Host "🔍 Vérification de la connexion MySQL..." -ForegroundColor $InfoColor

# Vérifier si Docker MySQL existe
$dockerContainer = docker ps -a --filter "name=parking_mysql" --format "{{.Names}}" 2>$null
if ($dockerContainer -eq "parking_mysql") {
    $dockerRunning = docker ps --filter "name=parking_mysql" --format "{{.Names}}" 2>$null
    if ($dockerRunning -eq "parking_mysql") {
        Write-Host "✅ MySQL Docker en cours d'exécution" -ForegroundColor $SuccessColor
    } else {
        Write-Host "⚠️  MySQL Docker arrêté" -ForegroundColor $WarningColor
        Write-Host "💡 Lancez: .\docker-start.ps1" -ForegroundColor $InfoColor
        $response = Read-Host "Démarrer MySQL Docker maintenant? (O/N)"
        if ($response -eq "O" -or $response -eq "o") {
            & "$ProjectRoot\docker-start.ps1"
            if ($LASTEXITCODE -ne 0) {
                Write-Host "❌ Impossible de démarrer MySQL" -ForegroundColor $ErrorColor
                exit 1
            }
        } else {
            Write-Host "⏩ Lancement de l'application sans MySQL (risque d'erreurs)" -ForegroundColor $WarningColor
        }
    }
} else {
    Write-Host "⚠️  MySQL Docker non configuré (l'application utilisera MySQL local)" -ForegroundColor $WarningColor
}

Write-Host ""

# Construire le classpath
$ClassPath = "target\classes;$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar"

# Lancement
Write-Host "╔════════════════════════════════════════════════════════════════╗" -ForegroundColor $SuccessColor
Write-Host "║                   🚀 LANCEMENT APPLICATION                     ║" -ForegroundColor $SuccessColor
Write-Host "╚════════════════════════════════════════════════════════════════╝" -ForegroundColor $SuccessColor
Write-Host ""

try {
    # Changer vers target/classes pour le contexte d'exécution
    Set-Location "$ProjectRoot\target\classes"
    
    # Lancer l'application
    java -cp $ClassPath com.examen.parking.MainApp
    
    $exitCode = $LASTEXITCODE
    
    # Retourner au répertoire du projet
    Set-Location $ProjectRoot
    
    if ($exitCode -ne 0) {
        Write-Host ""
        Write-Host "❌ L'application s'est terminée avec une erreur (code: $exitCode)" -ForegroundColor $ErrorColor
        exit $exitCode
    }
    
} catch {
    Write-Host ""
    Write-Host "❌ Erreur lors du lancement: $_" -ForegroundColor $ErrorColor
    Set-Location $ProjectRoot
    exit 1
}

Write-Host ""
Write-Host "✅ Application terminée" -ForegroundColor $SuccessColor
