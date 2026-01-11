# ╔════════════════════════════════════════════════════════════════╗
# ║        DOCKER MYSQL - Guide de Démarrage Ultra-Rapide         ║
# ╚════════════════════════════════════════════════════════════════╝

## 🚀 Démarrage en 30 secondes

### 1. Lancer Docker Desktop
Assurez-vous que Docker Desktop est démarré

### 2. Lancer MySQL
```powershell
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
.\docker-start.ps1
```

### 3. Tester la connexion
```powershell
.\docker-test.ps1
```

### 4. Lancer l'application
```powershell
cd target\classes
java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar" com.examen.parking.MainApp
```

✅ **C'est tout !**

---

## 📁 Fichiers Créés

| Fichier | Description |
|---------|-------------|
| `docker-compose.yml` | Configuration Docker Compose (MySQL 8.3) |
| `docker-start.ps1` | Script pour démarrer MySQL |
| `docker-stop.ps1` | Script pour arrêter MySQL |
| `docker-test.ps1` | Script pour tester la connexion |
| `docker/init.sql` | Script d'initialisation (tables) |
| `.env` | Variables d'environnement |
| `DOCKER_README.md` | Documentation complète |

---

## 🔧 Configuration MySQL Docker

```yaml
Host:     localhost
Port:     3306
Database: parking_db
User:     root
Password: 0645451929azer
```

**URL JDBC** :
```
jdbc:mysql://localhost:3306/parking_db
```

---

## 🎯 Commandes Essentielles

```powershell
# Démarrer MySQL
.\docker-start.ps1

# Arrêter MySQL
.\docker-stop.ps1

# Voir les logs
.\docker-start.ps1 -Logs

# Redémarrer proprement (efface données)
.\docker-start.ps1 -Clean

# Tester la connexion
.\docker-test.ps1

# Connexion MySQL CLI
docker exec -it parking_mysql mysql -uroot -p0645451929azer

# Voir le statut
docker ps
```

---

## ❓ Résolution Rapide

### Port 3306 déjà utilisé ?
```powershell
# Arrêter MySQL local
Stop-Service MySQL80

# OU changer le port Docker dans docker-compose.yml:
# ports: - "3307:3306"
```

### Docker pas installé ?
Télécharger: https://www.docker.com/products/docker-desktop

### Conteneur ne démarre pas ?
```powershell
docker logs parking_mysql
.\docker-start.ps1 -Clean
```

---

## 📚 Documentation Complète

Voir [DOCKER_README.md](DOCKER_README.md) pour :
- Guide détaillé
- Toutes les commandes Docker
- Scénarios d'utilisation
- Dépannage avancé
- FAQ complète

---

## ✅ Checklist de Vérification

Avant de lancer l'application Java :

- [ ] Docker Desktop lancé
- [ ] `.\docker-start.ps1` exécuté
- [ ] `.\docker-test.ps1` réussi (tous les tests verts)
- [ ] `docker ps` montre `parking_mysql`
- [ ] Application Java compilée

---

## 💡 Astuces

**Démarrage automatique** : Ajoutez `.\docker-start.ps1` dans le démarrage Windows

**Plusieurs versions MySQL** : Changez le port dans docker-compose.yml

**Sauvegarde rapide** :
```bash
docker exec parking_mysql mysqldump -uroot -p0645451929azer parking_db > backup.sql
```

**Restauration rapide** :
```bash
docker exec -i parking_mysql mysql -uroot -p0645451929azer parking_db < backup.sql
```

---

🎉 **MySQL Docker est prêt !** Lancez votre application Java.
