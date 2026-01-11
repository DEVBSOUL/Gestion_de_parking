# 🚀 Lancement de l'Application - Guide Complet

## ✨ **Méthode Ultra-Simple** (Recommandée)

### Depuis N'IMPORTE OÙ :

```powershell
# Double-cliquez sur run.bat
# OU
.\run.bat

# OU en PowerShell
.\run.ps1
```

**C'est tout !** 🎉

---

## 📋 **Options Disponibles**

### Lancement Normal
```powershell
.\run.ps1
```
- ✅ Vérifie si compilation nécessaire
- ✅ Compile uniquement si besoin
- ✅ Lance l'application

### Recompilation Propre
```powershell
.\run.ps1 -Clean
```
- 🔨 Force `mvn clean compile`
- ✅ Puis lance l'application

### Lancement Sans Compilation
```powershell
.\run.ps1 -NoCompile
```
- ⚡ Saute l'étape de compilation
- ✅ Lance directement l'application

---

## 🎯 **Depuis N'importe Quel Répertoire**

### Windows Explorer
1. **Double-cliquez** sur [run.bat](run.bat)
2. L'application démarre automatiquement

### Terminal PowerShell (n'importe où)
```powershell
# Depuis le bureau
cd ~\Desktop
C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.bat

# Depuis n'importe où
C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.ps1

# Ou créez un alias
Set-Alias parking "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.ps1"
parking  # Lance l'app depuis n'importe où !
```

### CMD (Invite de commandes)
```cmd
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
run.bat
```

---

## 🔧 **Création d'un Raccourci Bureau**

### Méthode 1: Glisser-Déposer
1. Clic droit sur [run.bat](run.bat)
2. "Envoyer vers" → "Bureau (créer un raccourci)"
3. Renommez en "🚗 Parking App"

### Méthode 2: PowerShell
```powershell
$WshShell = New-Object -ComObject WScript.Shell
$Shortcut = $WshShell.CreateShortcut("$env:USERPROFILE\Desktop\Parking App.lnk")
$Shortcut.TargetPath = "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.bat"
$Shortcut.IconLocation = "C:\Windows\System32\SHELL32.dll,43"
$Shortcut.Save()
Write-Host "✅ Raccourci créé sur le bureau" -ForegroundColor Green
```

---

## 📊 **Que Fait le Script ?**

```
┌─────────────────────────────────────────┐
│  1. Détecte le répertoire du projet    │
│  2. Vérifie Java et Maven               │
│  3. Compile (si nécessaire)             │
│  4. Vérifie MySQL (Docker ou local)     │
│  5. Construit le classpath              │
│  6. Lance l'application                 │
└─────────────────────────────────────────┘
```

### Vérifications Automatiques
- ✅ Maven installé ?
- ✅ Java installé ?
- ✅ Classes compilées ?
- ✅ MySQL Docker en cours ?
- ✅ Classpath correct ?

### Gestion MySQL
```powershell
# Si MySQL Docker existe mais est arrêté
⚠️  MySQL Docker arrêté
💡 Lancez: .\docker-start.ps1
Démarrer MySQL Docker maintenant? (O/N)
```

---

## 🎨 **Exemples d'Utilisation**

### Développement Normal
```powershell
# Editer code → Sauvegarder → Lancer
.\run.ps1
```

### Après Modification Majeure
```powershell
# Force recompilation complète
.\run.ps1 -Clean
```

### Tests Rapides
```powershell
# Pas de compilation, lance direct
.\run.ps1 -NoCompile
```

---

## ⚡ **Alias PowerShell (Permanent)**

Ajoutez à votre profil PowerShell :

```powershell
# Ouvrir le profil
notepad $PROFILE

# Ajouter cette ligne
function parking { & "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.ps1" @args }

# Sauvegarder et recharger
. $PROFILE

# Maintenant utilisez depuis n'importe où:
parking           # Lance l'app
parking -Clean    # Recompile puis lance
parking -NoCompile # Lance sans compiler
```

---

## 🆚 **Comparaison des Méthodes**

| Méthode | Simplicité | Depuis N'importe Où | Auto-Compilation |
|---------|------------|---------------------|------------------|
| **run.bat** | ⭐⭐⭐⭐⭐ | ✅ (chemin absolu) | ✅ |
| **run.ps1** | ⭐⭐⭐⭐⭐ | ✅ (chemin absolu) | ✅ |
| **Alias PowerShell** | ⭐⭐⭐⭐⭐ | ✅ | ✅ |
| **Raccourci Bureau** | ⭐⭐⭐⭐⭐ | ✅ (double-clic) | ✅ |
| **mvn exec:java** | ⭐⭐⭐ | ❌ (doit être dans parking/) | ✅ |
| **java -cp ...** | ⭐ | ❌ (complexe) | ❌ |

---

## 🐛 **Dépannage**

### "mvn n'est pas reconnu"
```powershell
# Ajoutez Maven au PATH
$env:Path += ";C:\Program Files\Apache\maven\bin"
```

### "java n'est pas reconnu"
```powershell
# Ajoutez Java au PATH
$env:Path += ";C:\Program Files\Java\jdk-17\bin"
```

### "Erreur de compilation"
```powershell
# Recompilation complète
.\run.ps1 -Clean

# Ou manuellement
mvn clean compile
```

### "Impossible de se connecter à MySQL"
```powershell
# Vérifier MySQL Docker
docker ps | Select-String "parking_mysql"

# Démarrer MySQL
.\docker-start.ps1

# Tester connexion
.\docker-test.ps1
```

---

## 📁 **Structure des Fichiers**

```
parking/
├── run.ps1          ← Script PowerShell principal
├── run.bat          ← Lanceur batch (double-clic)
├── docker-start.ps1 ← Démarrer MySQL
├── docker-stop.ps1  ← Arrêter MySQL
├── docker-test.ps1  ← Tester MySQL
└── RUN_README.md    ← Ce fichier
```

---

## 🎯 **Workflow Recommandé**

### Premier Lancement
```powershell
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
.\docker-start.ps1    # Démarrer MySQL
.\run.ps1             # Lancer l'app
```

### Développement Quotidien
```powershell
# Double-cliquez sur run.bat
# OU
.\run.ps1
```

### Après Git Pull
```powershell
.\run.ps1 -Clean      # Recompile tout
```

---

## 💡 **Astuce Pro**

Créez un script global dans `C:\Scripts\`:

```powershell
# C:\Scripts\parking.ps1
& "C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking\run.ps1" @args

# Ajoutez C:\Scripts au PATH
$env:Path += ";C:\Scripts"

# Maintenant depuis N'IMPORTE OÙ:
parking              # Lance l'app
parking -Clean       # Recompile
```

---

## ✅ **Checklist Rapide**

Avant de lancer pour la première fois :

- [ ] Docker Desktop installé et démarré
- [ ] MySQL Docker lancé (`.\docker-start.ps1`)
- [ ] Java 17+ installé
- [ ] Maven installé
- [ ] Projet compilé (`mvn compile`) OU utilisez `.\run.ps1 -Clean`

---

🎉 **Vous pouvez maintenant lancer votre application en UN CLIC de N'IMPORTE OÙ !**
