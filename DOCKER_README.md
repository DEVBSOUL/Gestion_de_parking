# 🐳 MySQL Docker - Guide d'Utilisation

## 📋 Prérequis

1. **Docker Desktop** installé et en cours d'exécution
   - Télécharger depuis: https://www.docker.com/products/docker-desktop
   - Version Windows, macOS ou Linux

2. **Port 3306 libre**
   - Si MySQL local est installé, l'arrêter ou changer le port dans docker-compose.yml

---

## 🚀 Démarrage Rapide (3 étapes)

### 1️⃣ Lancer MySQL dans Docker

**PowerShell** :
```powershell
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
.\docker-start.ps1
```

**Commande Docker Compose manuelle** :
```bash
docker-compose up -d
```

### 2️⃣ Vérifier que MySQL est prêt

```powershell
docker ps
```

Vous devez voir :
```
CONTAINER ID   IMAGE         PORTS                    NAMES
xxxxx          mysql:8.3.0   0.0.0.0:3306->3306/tcp   parking_mysql
```

### 3️⃣ Lancer l'application Java

```powershell
cd target\classes
java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar" com.examen.parking.MainApp
```

✅ **L'application se connecte maintenant à MySQL Docker !**

---

## 🔧 Configuration Docker

### docker-compose.yml

```yaml
services:
  mysql:
    image: mysql:8.3.0
    container_name: parking_mysql
    ports:
      - "3306:3306"
    environment:
      MYSQL_ROOT_PASSWORD: 0645451929azer
      MYSQL_DATABASE: parking_db
      MYSQL_USER: parking_user
      MYSQL_PASSWORD: parking123
    volumes:
      - mysql_data:/var/lib/mysql
```

### Informations de Connexion

| Paramètre | Valeur |
|-----------|--------|
| **Host** | `localhost` |
| **Port** | `3306` |
| **Database** | `parking_db` |
| **User (root)** | `root` |
| **Password** | `0645451929azer` |
| **User (app)** | `parking_user` |
| **Password** | `parking123` |

**URL JDBC** :
```
jdbc:mysql://localhost:3306/parking_db
```

---

## 📜 Scripts PowerShell Disponibles

### 🟢 docker-start.ps1

**Démarrage normal** :
```powershell
.\docker-start.ps1
```

**Démarrage avec logs** :
```powershell
.\docker-start.ps1 -Logs
```

**Redémarrage complet (efface données)** :
```powershell
.\docker-start.ps1 -Clean
```

### 🔴 docker-stop.ps1

**Arrêt simple** :
```powershell
.\docker-stop.ps1
```

**Arrêt + suppression conteneur** :
```powershell
.\docker-stop.ps1 -Remove
```

---

## 🔨 Commandes Docker Utiles

### Gestion du Conteneur

```bash
# Voir les conteneurs en cours
docker ps

# Voir tous les conteneurs (même arrêtés)
docker ps -a

# Arrêter le conteneur
docker stop parking_mysql

# Démarrer le conteneur
docker start parking_mysql

# Redémarrer le conteneur
docker restart parking_mysql

# Supprimer le conteneur
docker rm parking_mysql
```

### Logs et Monitoring

```bash
# Voir les logs en direct
docker logs -f parking_mysql

# Voir les 100 dernières lignes
docker logs --tail 100 parking_mysql

# Statistiques du conteneur
docker stats parking_mysql

# Inspecter le conteneur
docker inspect parking_mysql
```

### Accès MySQL CLI

```bash
# Connexion root
docker exec -it parking_mysql mysql -uroot -p0645451929azer

# Connexion user app
docker exec -it parking_mysql mysql -uparking_user -pparking123 parking_db

# Exécuter une commande SQL directe
docker exec parking_mysql mysql -uroot -p0645451929azer -e "SHOW DATABASES;"
```

### Gestion des Données

```bash
# Sauvegarder la base
docker exec parking_mysql mysqldump -uroot -p0645451929azer parking_db > backup.sql

# Restaurer la base
docker exec -i parking_mysql mysql -uroot -p0645451929azer parking_db < backup.sql

# Lister les volumes
docker volume ls

# Supprimer le volume (ATTENTION: efface toutes les données!)
docker volume rm parking_mysql_data
```

---

## 🔄 Scénarios d'Utilisation

### Scénario 1 : Première Installation

```powershell
# 1. Lancer Docker Desktop

# 2. Démarrer MySQL
.\docker-start.ps1

# 3. Attendre que MySQL soit prêt (healthcheck)
# Le script attend automatiquement

# 4. Vérifier la connexion
docker exec parking_mysql mysql -uroot -p0645451929azer -e "SHOW DATABASES;"

# 5. Lancer l'application Java
cd target\classes
java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar" com.examen.parking.MainApp
```

### Scénario 2 : Redémarrage après Arrêt PC

```powershell
# Docker Desktop se lance automatiquement (si configuré)

# Le conteneur peut redémarrer automatiquement (restart: unless-stopped)
# Sinon, redémarrer manuellement:
.\docker-start.ps1
```

### Scénario 3 : Réinitialisation Complète

```powershell
# Supprimer tout et repartir de zéro
.\docker-start.ps1 -Clean

# Cela va :
# - Arrêter le conteneur
# - Supprimer le conteneur
# - Supprimer le volume (données MySQL)
# - Recréer tout depuis le début
```

### Scénario 4 : Migration MySQL Local → Docker

```powershell
# 1. Exporter la base MySQL locale
mysqldump -uroot -p0645451929azer parking_db > parking_backup.sql

# 2. Lancer MySQL Docker
.\docker-start.ps1

# 3. Importer dans Docker
docker exec -i parking_mysql mysql -uroot -p0645451929azer parking_db < parking_backup.sql

# 4. Vérifier
docker exec parking_mysql mysql -uroot -p0645451929azer -e "USE parking_db; SHOW TABLES;"
```

---

## ⚙️ Modification de DatabaseConnection.java

Si vous voulez basculer entre MySQL local et Docker, modifiez le fichier :

**Fichier** : `src/main/java/com/examen/parking/util/DatabaseConnection.java`

### Option 1 : MySQL Docker (par défaut)

```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_db";
private static final String USER = "root";
private static final String PASSWORD = "0645451929azer";
```

### Option 2 : MySQL Local (si vous aviez une installation locale)

```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_db";
private static final String USER = "root";
private static final String PASSWORD = "votre_mot_de_passe_local";
```

### Option 3 : Configuration Dynamique (recommandé)

```java
// Détection automatique : essayer Docker, sinon local
private static final String URL = System.getenv("DB_URL") != null 
    ? System.getenv("DB_URL") 
    : "jdbc:mysql://localhost:3306/parking_db";
private static final String USER = System.getenv("DB_USER") != null 
    ? System.getenv("DB_USER") 
    : "root";
private static final String PASSWORD = System.getenv("DB_PASSWORD") != null 
    ? System.getenv("DB_PASSWORD") 
    : "0645451929azer";
```

Puis lancer avec variables d'environnement :
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/parking_db"
$env:DB_USER="root"
$env:DB_PASSWORD="0645451929azer"
java -cp ... com.examen.parking.MainApp
```

---

## 🐛 Dépannage

### Problème 1 : "Cannot connect to Docker daemon"

**Cause** : Docker Desktop n'est pas démarré

**Solution** :
```powershell
# Lancer Docker Desktop manuellement
# Ou via PowerShell:
Start-Process "C:\Program Files\Docker\Docker\Docker Desktop.exe"
```

### Problème 2 : "Port 3306 already in use"

**Cause** : MySQL local ou autre service utilise le port 3306

**Solution 1** : Arrêter MySQL local
```powershell
# Arrêter le service MySQL Windows
Stop-Service MySQL80
```

**Solution 2** : Changer le port Docker
```yaml
# Dans docker-compose.yml
ports:
  - "3307:3306"  # Utiliser 3307 au lieu de 3306

# Puis modifier URL JDBC:
jdbc:mysql://localhost:3307/parking_db
```

### Problème 3 : "Access denied for user 'root'@'localhost'"

**Cause** : Mot de passe incorrect

**Solution** : Vérifier que le mot de passe dans docker-compose.yml correspond à DatabaseConnection.java

### Problème 4 : "Unknown database 'parking_db'"

**Cause** : Base de données pas créée

**Solution** :
```bash
# Vérifier les logs
docker logs parking_mysql

# Créer manuellement
docker exec parking_mysql mysql -uroot -p0645451929azer -e "CREATE DATABASE IF NOT EXISTS parking_db;"
```

### Problème 5 : Conteneur ne démarre pas

**Solution** :
```powershell
# Voir les logs d'erreur
docker logs parking_mysql

# Supprimer et recréer
.\docker-start.ps1 -Clean
```

---

## 📊 Avantages de Docker vs MySQL Local

| Aspect | MySQL Local | MySQL Docker |
|--------|-------------|--------------|
| **Installation** | Complexe (installer .msi) | Simple (1 commande) |
| **Configuration** | Manuelle | Automatique via docker-compose.yml |
| **Isolation** | Non (conflits possibles) | Oui (environnement isolé) |
| **Portabilité** | Non | Oui (même config partout) |
| **Versions multiples** | Difficile | Facile (plusieurs conteneurs) |
| **Sauvegarde/Restauration** | Manuelle | Simple (volumes Docker) |
| **Nettoyage** | Difficile | Simple (docker rm) |
| **Performance** | Native | Légèrement moins performant |

---

## 🎯 Checklist de Vérification

Avant de dire "ça marche" :

- [ ] Docker Desktop installé et lancé
- [ ] `docker --version` fonctionne
- [ ] `.\docker-start.ps1` exécuté sans erreur
- [ ] `docker ps` montre `parking_mysql` avec status "healthy"
- [ ] Connexion MySQL réussie : `docker exec -it parking_mysql mysql -uroot -p0645451929azer`
- [ ] Base `parking_db` existe : `SHOW DATABASES;`
- [ ] Tables créées : `USE parking_db; SHOW TABLES;`
- [ ] Application Java se connecte sans erreur
- [ ] Données persistent après redémarrage conteneur

---

## 📝 FAQ

### Q: Les données sont-elles perdues si je redémarre le conteneur ?

**R:** Non. Les données sont stockées dans un volume Docker (`mysql_data`) qui persiste entre les redémarrages.

### Q: Puis-je utiliser MySQL local ET Docker en même temps ?

**R:** Oui, en changeant le port Docker (ex: 3307 au lieu de 3306).

### Q: Comment voir le schéma de la base ?

**R:**
```bash
docker exec parking_mysql mysql -uroot -p0645451929azer -e "USE parking_db; DESCRIBE vehicules;"
```

### Q: Comment réinitialiser le mot de passe root ?

**R:** Impossible de changer le mot de passe root une fois le conteneur créé. Il faut supprimer et recréer :
```powershell
.\docker-start.ps1 -Clean
```

### Q: Docker consomme-t-il beaucoup de ressources ?

**R:** Non. MySQL dans Docker consomme environ 200-400 MB de RAM, similaire à MySQL local.

---

## 🎓 Ressources Complémentaires

- **Documentation Docker** : https://docs.docker.com/
- **MySQL Docker Hub** : https://hub.docker.com/_/mysql
- **Docker Compose** : https://docs.docker.com/compose/

---

## ✅ Résumé

**Pour démarrer MySQL Docker** :
```powershell
.\docker-start.ps1
```

**Pour arrêter MySQL Docker** :
```powershell
.\docker-stop.ps1
```

**URL JDBC** :
```
jdbc:mysql://localhost:3306/parking_db
```

**C'est tout !** 🎉

---

💡 **Astuce** : Ajoutez `.\docker-start.ps1` dans un raccourci au démarrage de Windows pour lancer MySQL automatiquement.

🔗 **Support** : Si problème, vérifier d'abord `docker logs parking_mysql`
