# 🎯 HIBERNATE - GUIDE DE DÉMARRAGE RAPIDE

## ✅ IMPLÉMENTATION TERMINÉE

### 📦 Fichiers Créés

**Classes Java** :
1. `src/main/java/com/examen/parking/util/HibernateUtil.java` - SessionFactory singleton
2. `src/main/java/com/examen/parking/dao/hibernate/VehiculeDaoHibernate.java` - DAO Hibernate
3. `src/main/java/com/examen/parking/demo/HibernateDemo.java` - Classe de test

**Fichiers XML** :
4. `src/main/resources/hibernate.cfg.xml` - Configuration Hibernate (connexion MySQL)
5. `src/main/resources/Vehicule.hbm.xml` - Mapping Vehicule ↔ table vehicules

**Fichiers Modifiés** :
- `pom.xml` - Ajout dépendance Hibernate 5.6.15.Final
- `model/Vehicule.java` - Ajout dateEntree/dateSortie + constructeur no-arg
- `model/Voiture.java` - Ajout constructeur no-arg
- `model/Moto.java` - Ajout constructeur no-arg

---

## 🚀 COMMENT UTILISER

### Option 1 : Tester Hibernate (Démo Standalone)

```bash
# 1. Compiler
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
mvn clean compile

# 2. Exécuter la démo
mvn exec:java -Dexec.mainClass=com.examen.parking.demo.HibernateDemo
```

**Résultat attendu** :
```
=== DEMO: Hibernate ORM Implementation ===

✅ Hibernate SessionFactory initialized successfully
📊 Hibernate: 30 véhicules chargés
   Total véhicules: 30
   - 0123 (Voiture)
   - 064545 (Voiture)
   ...
✅ Hibernate DAO fonctionne correctement!
🔒 Hibernate SessionFactory closed
```

---

### Option 2 : Intégrer dans l'Application Existante

**Localiser dans MainApp.java** (ou ParkingSystemService) :

```java
// ========== AVANT (JDBC) ==========
VehiculeDaoJdbc vehiculeDao = new VehiculeDaoJdbc();
ParkingSystemService service = new ParkingSystemService(vehiculeDao);
```

**Remplacer par** :

```java
// ========== APRÈS (Hibernate) ==========
import com.examen.parking.util.HibernateUtil;
import com.examen.parking.dao.hibernate.VehiculeDaoHibernate;
import org.hibernate.SessionFactory;

SessionFactory sessionFactory = HibernateUtil.getSessionFactory();
VehiculeDaoHibernate vehiculeDao = new VehiculeDaoHibernate(sessionFactory);
ParkingSystemService service = new ParkingSystemService(vehiculeDao);
```

**À l'arrêt de l'application** :

```java
// Fermer Hibernate proprement
HibernateUtil.shutdown();
```

---

## 🔍 VÉRIFICATION RAPIDE

### Test 1 : Vérifier la compilation

```bash
cd C:\Users\lenovo\Desktop\ProjetJAVAAVANCE\parking
mvn clean compile
```

✅ Si succès : "BUILD SUCCESS"  
❌ Si échec : Vérifier pom.xml

### Test 2 : Vérifier les fichiers

```bash
# Classes compilées
dir target\classes\com\examen\parking\util\HibernateUtil.class
dir target\classes\com\examen\parking\dao\hibernate\VehiculeDaoHibernate.class

# Fichiers de configuration
dir src\main\resources\hibernate.cfg.xml
dir src\main\resources\Vehicule.hbm.xml
```

### Test 3 : Vérifier MySQL

```sql
-- Connexion MySQL
mysql -u root -p0645451929azer

-- Vérifier table vehicules
USE parking_db;
DESC vehicules;

-- Doit afficher :
-- matricule | varchar(50) | PK
-- type | varchar(20)
-- date_entree | timestamp | DEFAULT CURRENT_TIMESTAMP
-- date_sortie | timestamp | NULL
```

---

## 📊 ARCHITECTURE

```
┌─────────────────────────────────────────┐
│          UI SWING (Non modifiée)        │
│   (ExitVehiclePanel, EntryVehiclePanel) │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│      ParkingSystemService (Service)     │
│         (Logique Métier)                │
└──────────────────┬──────────────────────┘
                   │ IDao<Vehicule>
        ┌──────────┴──────────┐
        │                     │
┌───────▼────────┐   ┌────────▼──────────┐
│ VehiculeDaoJdbc│   │VehiculeDaoHibernate│
│   (JDBC SQL)   │   │  (Hibernate ORM)  │
└───────┬────────┘   └────────┬──────────┘
        │                     │
        └──────────┬──────────┘
                   │
        ┌──────────▼──────────┐
        │    MySQL Database   │
        │   (parking_db)      │
        └─────────────────────┘
```

**Avantage** : Changer de DAO (JDBC → Hibernate) sans toucher UI !

---

## 🎓 HIBERNATE vs JDBC

| Opération | JDBC | Hibernate |
|-----------|------|-----------|
| **SELECT ALL** | `SELECT * FROM vehicules` | `session.createQuery("FROM Vehicule")` |
| **SELECT BY ID** | `SELECT * WHERE matricule=?` | `session.get(Vehicule.class, matricule)` |
| **INSERT** | `INSERT INTO vehicules VALUES(...)` | `session.save(vehicule)` |
| **UPDATE** | `UPDATE vehicules SET ...` | `session.update(vehicule)` |
| **DELETE** | `DELETE FROM vehicules WHERE ...` | `session.delete(vehicule)` |
| **Mapping** | Manual (ResultSet → Object) | Automatique (XML) |
| **Transactions** | `connection.commit()` | `transaction.commit()` |

---

## ⚙️ CONFIGURATION HIBERNATE

### hibernate.cfg.xml (src/main/resources)

```xml
<property name="hibernate.connection.url">
    jdbc:mysql://localhost:3306/parking_db
</property>
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">0645451929azer</property>
<property name="hibernate.dialect">
    org.hibernate.dialect.MySQL8Dialect
</property>
<property name="hibernate.hbm2ddl.auto">validate</property>
<property name="hibernate.show_sql">true</property>
<mapping resource="Vehicule.hbm.xml"/>
```

**Modes hbm2ddl.auto** :
- `validate` - Vérifie schéma (RECOMMANDÉ en production)
- `update` - Met à jour schéma automatiquement
- `create` - Crée schéma (ATTENTION: supprime données!)
- `create-drop` - Crée puis supprime à la fermeture

### Vehicule.hbm.xml (Mapping)

```xml
<class name="Vehicule" table="vehicules" abstract="true">
    <id name="matricule" column="matricule" type="string">
        <generator class="assigned"/>
    </id>
    <property name="dateEntree" column="date_entree" type="timestamp"/>
    <property name="dateSortie" column="date_sortie" type="timestamp"/>
    <discriminator column="type" type="string"/>
    <subclass name="Voiture" discriminator-value="Voiture"/>
    <subclass name="Moto" discriminator-value="Moto"/>
</class>
```

**Stratégie d'héritage** : Table unique avec discriminateur (colonne `type`)

---

## 🐛 DÉPANNAGE

### Erreur : "Could not locate SessionFactory"

**Cause** : hibernate.cfg.xml introuvable  
**Solution** : Vérifier `src/main/resources/hibernate.cfg.xml` existe

### Erreur : "Unknown entity: Vehicule"

**Cause** : Mapping XML non chargé  
**Solution** : Vérifier `<mapping resource="Vehicule.hbm.xml"/>` dans hibernate.cfg.xml

### Erreur : "Table 'vehicules' doesn't exist"

**Cause** : Table MySQL manquante  
**Solution** :
```sql
CREATE TABLE vehicules (
    matricule VARCHAR(50) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    date_entree TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_sortie TIMESTAMP NULL
);
```

### Erreur : "Could not parse mapping document"

**Cause** : Erreur XML dans Vehicule.hbm.xml  
**Solution** : Vérifier syntaxe XML, DTD correct

### Erreur : "Access denied for user 'root'@'localhost'"

**Cause** : Mot de passe MySQL incorrect  
**Solution** : Vérifier mot de passe dans hibernate.cfg.xml

---

## 📝 EXEMPLES DE CODE

### Créer un véhicule

```java
SessionFactory sf = HibernateUtil.getSessionFactory();
VehiculeDaoHibernate dao = new VehiculeDaoHibernate(sf);

Vehicule v = new Voiture("TEST-123");
dao.create(v); // INSERT INTO vehicules
```

### Rechercher un véhicule

```java
Vehicule v = dao.readByMatricule("TEST-123");
if (v != null) {
    System.out.println("Trouvé: " + v.getType());
}
```

### Lister tous les véhicules

```java
List<Vehicule> list = dao.readAll();
for (Vehicule v : list) {
    System.out.println(v.getMatricule());
}
```

### Sortie d'un véhicule (soft delete)

```java
dao.updateDateSortie("TEST-123"); 
// UPDATE vehicules SET date_sortie = NOW()
```

### Supprimer définitivement

```java
dao.delete("TEST-123"); 
// DELETE FROM vehicules
```

---

## ✅ CHECKLIST FINALE

- [x] Dépendance Hibernate ajoutée au pom.xml
- [x] HibernateUtil.java créé (SessionFactory)
- [x] VehiculeDaoHibernate.java créé (DAO complet)
- [x] hibernate.cfg.xml créé (config MySQL)
- [x] Vehicule.hbm.xml créé (mapping)
- [x] Modèles mis à jour (dateEntree/dateSortie)
- [x] HibernateDemo.java créé (tests)
- [x] Compilation réussie
- [x] Compatible avec JDBC existant

🎉 **Hibernate est opérationnel !**

---

## 📞 SUPPORT

Pour toute question :
1. Lire ce guide
2. Consulter HIBERNATE_IMPLEMENTATION.md (détails complets)
3. Tester avec HibernateDemo
4. Vérifier logs Hibernate (show_sql=true)
