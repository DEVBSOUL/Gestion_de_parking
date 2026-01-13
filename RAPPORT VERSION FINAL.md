#  Application de Gestion de Parking
## Projet Java Avancé - 4IIR EMSI 2025-2026
Fait par : Soulaimane El younessi

---
<img src="Images/WhatsApp Image 2026-01-13 at 13.27.20.jpeg" alt="Photo personnel" width="300"/>
## 📋 Table des Matières

1. [Introduction Générale](#1-introduction-générale)
2. [Analyse et Conception](#2-analyse-et-conception)
3. [Environnement Technique](#3-environnement-technique)
4. [Architecture et Implémentation](#4-architecture-et-implémentation)
5. [Interface Utilisateur et Tests](#5-interface-utilisateur-et-tests)
6. [Guide de Démarrage](#6-guide-de-démarrage)
7. [Conclusion et Perspectives](#7-conclusion-et-perspectives)
8. [Webographie](#8-webographie)

---

## 1. Introduction Générale

### 1.1 Contexte du Projet

Ce projet s'inscrit dans le cadre du module **Java Avancé** de la formation 4IIR à l'EMSI. Il vise à développer une application desktop complète de gestion de parking utilisant les technologies Java avancées (JDBC, Hibernate ORM, Swing, Design Patterns).

### 1.2 Problématique

Les systèmes de gestion de parking traditionnels souffrent de plusieurs limitations :
- ❌ Gestion manuelle sujette aux erreurs humaines
- ❌ Absence de traçabilité et d'historique
- ❌ Difficulté à visualiser l'occupation en temps réel
- ❌ Perte de données lors des redémarrages
- ❌ Manque de génération automatique de tickets

### 1.3 Objectifs

L'application développée permet de :

✅ **Gestion des Entrées/Sorties** : Enregistrer l'arrivée et le départ des véhicules  
✅ **Visualisation en Temps Réel** : Afficher l'état des 100 places de parking  
✅ **Génération de Tickets** : Créer automatiquement des tickets avec QR codes  
✅ **Historique Complet** : Consulter l'historique des véhicules avec dates d'entrée/sortie  
✅ **Dashboard Statistique** : Afficher les KPIs (places libres, taux d'occupation)  
✅ **Persistence des Données** : Stockage MySQL avec soft delete  
✅ **Architecture Flexible** : Support JDBC et Hibernate ORM  
✅ **Déploiement Simplifié** : MySQL dockerisé avec scripts automatisés  

---

## 2. Analyse et Conception

### 2.1 Spécification des Besoins

#### 2.1.1 Besoins Fonctionnels

| ID | Besoin | Priorité |
|----|--------|----------|
| BF01 | Enregistrer un véhicule (matricule, type) à l'entrée | 🔴 Haute |
| BF02 | Enregistrer la sortie d'un véhicule avec calcul automatique de la durée | 🔴 Haute |
| BF03 | Visualiser les 100 places de parking avec statut (Libre/Occupé) | 🔴 Haute |
| BF04 | Générer un ticket PDF avec QR code | 🟠 Moyenne |
| BF05 | Afficher l'historique complet des véhicules | 🟠 Moyenne |
| BF06 | Afficher les statistiques (Dashboard) | 🟢 Basse |
| BF07 | Filtrer les véhicules actifs (non sortis) | 🔴 Haute |

#### 2.1.2 Besoins Non-Fonctionnels

- **Performance** : Temps de réponse < 1 seconde pour toutes les opérations
- **Ergonomie** : Interface Swing intuitive avec icônes et codes couleur
- **Fiabilité** : Persistence des données même après fermeture de l'application
- **Maintenabilité** : Architecture en couches (MVC + DAO)
- **Extensibilité** : Support de deux technologies d'accès aux données (JDBC et Hibernate)
- **Portabilité** : Base de données MySQL dockerisée

### 2.2 Conception UML

#### 2.2.1 Diagramme de Cas d'Utilisation

```
┌─────────────────┐
│   Utilisateur   │
└────────┬────────┘
         │
         ├──────────> (Enregistrer Entrée Véhicule)
         │
         ├──────────> (Enregistrer Sortie Véhicule)
         │
         ├──────────> (Consulter Places Disponibles)
         │
         ├──────────> (Générer Ticket)
         │
         ├──────────> (Consulter Historique)
         │
         └──────────> (Visualiser Dashboard)
```

#### 2.2.2 Diagramme de Classes (Simplifié)

```
┌─────────────────────────┐
│      <<abstract>>       │
│       Vehicule          │
├─────────────────────────┤
│ - matricule: String     │
│ - dateEntree: Timestamp │
│ - dateSortie: Timestamp │
├─────────────────────────┤
│ + getType(): String     │
└──────────┬──────────────┘
           │
    ┌──────┴──────┐
    │             │
┌───▼────┐   ┌───▼────┐
│ Voiture│   │  Moto  │
├────────┤   ├────────┤
│-places │   │-cylindree│
└────────┘   └────────┘

┌──────────────────────────────┐
│    <<interface>>             │
│      IDao<T>                 │
├──────────────────────────────┤
│ + create(T): void            │
│ + readAll(): List<T>         │
│ + readByMatricule(String): T │
│ + delete(String): void       │
└──────────────┬───────────────┘
               │
    ┌──────────┴──────────┐
    │                     │
┌───▼────────────┐  ┌────▼───────────┐
│VehiculeDaoJdbc │  │VehiculeDaoHibernate│
└────────────────┘  └────────────────┘

┌─────────────────────────────┐
│   VehiculeService           │
├─────────────────────────────┤
│ - vehiculeDao: IDao         │
│ - eventManager: Observer    │
├─────────────────────────────┤
│ + ajouterVehicule()         │
│ + retirerVehicule()         │
│ + obtenirTousLesVehicules() │
└─────────────────────────────┘
```

### 2.3 Conception de la Base de Données

#### 2.3.1 Modèle Logique de Données (MLD)

```
┌─────────────────────────────────────┐
│           vehicules                 │
├─────────────────────────────────────┤
│ matricule      VARCHAR(50)   PK     │
│ type           VARCHAR(20)   NOT NULL│
│ date_entree    TIMESTAMP     DEFAULT CURRENT_TIMESTAMP│
│ date_sortie    TIMESTAMP     NULL    │
└─────────────────────────────────────┘

┌─────────────────────────────────────┐
│        parking_tickets              │
├─────────────────────────────────────┤
│ id             INT           PK AUTO │
│ matricule      VARCHAR(50)   FK     │
│ type           VARCHAR(50)           │
│ nom_complet    VARCHAR(100)          │
│ date_entree    TIMESTAMP             │
│ date_sortie    TIMESTAMP     NULL    │
│ duree          VARCHAR(50)           │
│ montant        DECIMAL(10,2)         │
└─────────────────────────────────────┘
```

#### 2.3.2 Dictionnaire de Données

**Table : vehicules**

| Champ | Type | Taille | Contrainte | Description |
|-------|------|--------|------------|-------------|
| matricule | VARCHAR | 50 | PK, NOT NULL | Immatriculation unique du véhicule |
| type | VARCHAR | 20 | NOT NULL | Type de véhicule (Voiture/Moto) |
| date_entree | TIMESTAMP | - | DEFAULT CURRENT_TIMESTAMP | Date/heure d'entrée |
| date_sortie | TIMESTAMP | - | NULL | Date/heure de sortie (NULL = encore présent) |

**Table : parking_tickets**

| Champ | Type | Taille | Contrainte | Description |
|-------|------|--------|------------|-------------|
| id | INT | - | PK, AUTO_INCREMENT | Identifiant unique du ticket |
| matricule | VARCHAR | 50 | FK → vehicules | Référence au véhicule |
| type | VARCHAR | 50 | NULL | Type de véhicule (redondance pour historique) |
| nom_complet | VARCHAR | 100 | NULL | Nom du propriétaire |
| date_entree | TIMESTAMP | - | NOT NULL | Date/heure d'entrée |
| date_sortie | TIMESTAMP | - | NULL | Date/heure de sortie |
| duree | VARCHAR | 50 | NULL | Durée de stationnement calculée |
| montant | DECIMAL | 10,2 | NULL | Montant à payer |

---

## 3. Environnement Technique

### 3.1 Technologies Utilisées

| Composant | Technologie | Version | Rôle |
|-----------|-------------|---------|------|
| **Langage** | Java | 17 (LTS) | Langage de développement |
| **IDE** | VS Code | Latest | Environnement de développement |
| **Build Tool** | Maven | 3.13.0 | Gestion des dépendances |
| **SGBD** | MySQL | 8.3.0 | Base de données relationnelle |
| **Containerisation** | Docker | Latest | Virtualisation MySQL |
| **GUI Framework** | Swing | Built-in Java | Interface graphique |
| **ORM** | Hibernate | 5.6.15.Final | Mapping objet-relationnel |
| **JDBC Driver** | MySQL Connector/J | 8.3.0 | Connexion base de données |

### 3.2 Dépendances Maven (pom.xml)

```xml
<dependencies>
    <!-- MySQL JDBC Driver -->
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.3.0</version>
    </dependency>

    <!-- Hibernate ORM -->
    <dependency>
        <groupId>org.hibernate</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>5.6.15.Final</version>
    </dependency>

    <!-- Bibliothèque PDF (iText) -->
    <dependency>
        <groupId>com.itextpdf</groupId>
        <artifactId>itextpdf</artifactId>
        <version>5.5.13.3</version>
    </dependency>

    <!-- QR Code Generator -->
    <dependency>
        <groupId>com.google.zxing</groupId>
        <artifactId>core</artifactId>
        <version>3.5.1</version>
    </dependency>
</dependencies>
```

### 3.3 Configuration Docker

**docker-compose.yml**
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
    volumes:
      - mysql_data:/var/lib/mysql
      - ./docker/init.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD", "mysqladmin", "ping", "-h", "localhost"]
      interval: 10s
      timeout: 5s
      retries: 5
```

---

## 4. Architecture et Implémentation

### 4.1 Architecture Logicielle (Couches)

```
┌────────────────────────────────────────────┐
│           Couche Présentation              │
│  (UI - Swing Panels)                       │
│  ├─ DashboardPanel                         │
│  ├─ EnterVehiclePanel                      │
│  ├─ ExitVehiclePanel                       │
│  ├─ TicketManagementPanel                  │
│  ├─ ParkingSpotPanel                       │
│  └─ HistoriquePanel                        │
└──────────────┬─────────────────────────────┘
               │
┌──────────────▼─────────────────────────────┐
│        Couche Service (Métier)             │
│  ├─ VehiculeService                        │
│  ├─ ParkingEventManager (Observer)         │
│  └─ TicketService                          │
└──────────────┬─────────────────────────────┘
               │
┌──────────────▼─────────────────────────────┐
│       Couche DAO (Accès Données)           │
│  ├─ IDao<T> (Interface générique)          │
│  ├─ VehiculeDaoJdbc (JDBC)                 │
│  ├─ VehiculeDaoHibernate (ORM)             │
│  └─ DatabaseConnection                     │
└──────────────┬─────────────────────────────┘
               │
┌──────────────▼─────────────────────────────┐
│       Couche Données (Persistance)         │
│  ├─ MySQL 8.3.0 (Docker)                   │
│  └─ Hibernate SessionFactory               │
└────────────────────────────────────────────┘
```

### 4.2 Organisation des Packages

```
com.examen.parking
├── MainApp.java                    # Point d'entrée
│
├── model/                          # Entités métier (POJO)
│   ├── Vehicule.java              # Classe abstraite
│   ├── Voiture.java               # Hérite de Vehicule
│   └── Moto.java                  # Hérite de Vehicule
│
├── dao/                            # Data Access Objects
│   ├── IDao.java                  # Interface générique
│   ├── VehiculeDaoJdbc.java       # Implémentation JDBC
│   ├── VehiculeDaoHibernate.java  # Implémentation Hibernate
│   └── DatabaseConnection.java    # Singleton connexion
│
├── service/                        # Logique métier
│   ├── VehiculeService.java       # Business logic
│   ├── ParkingEventManager.java   # Observer pattern
│   └── ParkingEventObserver.java  # Interface observer
│
├── ui/                             # Interface graphique
│   ├── DashboardPanel.java
│   ├── EnterVehiclePanel.java
│   ├── ExitVehiclePanel.java
│   ├── TicketManagementPanel.java
│   ├── ParkingSpotPanel.java
│   └── HistoriquePanel.java
│
└── util/                           # Utilitaires
    └── HibernateUtil.java         # SessionFactory Singleton
```

### 4.3 Design Patterns Utilisés

#### 4.3.1 **Singleton Pattern**

**Utilisation** : Garantir une seule instance de connexion à la base de données.

```java
public class DatabaseConnection {
    private static Connection connection = null;
    
    private DatabaseConnection() {} // Constructeur privé
    
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            String url = "jdbc:mysql://localhost:3306/parking_db";
            String user = "root";
            String password = "0645451929azer";
            connection = DriverManager.getConnection(url, user, password);
        }
        return connection;
    }
}
```

**Justification** : Évite la création multiple de connexions coûteuses en ressources.

#### 4.3.2 **DAO Pattern (Data Access Object)**

**Utilisation** : Isoler la logique d'accès aux données du reste de l'application.

```java
public interface IDao<T> {
    void create(T entity) throws ParkingException;
    List<T> readAll() throws ParkingException;
    T readByMatricule(String matricule) throws ParkingException;
    void delete(String matricule) throws ParkingException;
}
```

**Justification** : Permet de changer la technologie de persistence (JDBC → Hibernate) sans modifier la couche service.

#### 4.3.3 **Observer Pattern**

**Utilisation** : Notifier tous les panels UI lorsque l'état du parking change.

```java
public interface ParkingEventObserver {
    void onParkingEvent();
}

public class ParkingEventManager {
    private static ParkingEventManager instance;
    private List<ParkingEventObserver> observers = new ArrayList<>();
    
    public void notifyObservers() {
        for (ParkingEventObserver observer : observers) {
            observer.onParkingEvent();
        }
    }
}
```

**Justification** : Couplage faible entre les composants UI. Un changement dans une partie de l'interface met à jour automatiquement les autres.

#### 4.3.4 **Soft Delete Pattern**

**Utilisation** : Marquer les enregistrements comme supprimés au lieu de les détruire.

```java
public void updateDateSortie(String matricule) throws ParkingException {
    String sql = "UPDATE vehicules SET date_sortie = NOW() WHERE matricule = ?";
    try (PreparedStatement stmt = conn.prepareStatement(sql)) {
        stmt.setString(1, matricule);
        stmt.executeUpdate();
    }
}
```

**Justification** : Conserve l'historique complet pour audit et reporting.

### 4.4 Extraits de Code Clés

#### 4.4.1 Gestion Avancée des Transactions avec Try-With-Resources

```java
public void create(Vehicule vehicule) throws ParkingException {
    String sql = "INSERT INTO vehicules (matricule, type, date_entree) VALUES (?, ?, NOW())";
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql)) {
        
        stmt.setString(1, vehicule.getMatricule());
        stmt.setString(2, vehicule.getType());
        
        int rowsAffected = stmt.executeUpdate();
        if (rowsAffected == 0) {
            throw new ParkingException("Échec de l'insertion du véhicule");
        }
        
    } catch (SQLException e) {
        throw new ParkingException("Erreur lors de la création du véhicule: " + e.getMessage());
    }
}
```

**Avantage** : Fermeture automatique des ressources (évite les fuites mémoire).

#### 4.4.2 Mapping Hibernate XML (Sans Annotations)

**Vehicule.hbm.xml**
```xml
<hibernate-mapping package="com.examen.parking.model">
    <class name="Vehicule" table="vehicules" abstract="true">
        <id name="matricule" column="matricule" type="string">
            <generator class="assigned"/>
        </id>
        <discriminator column="type" type="string"/>
        <property name="dateEntree" column="date_entree" type="timestamp"/>
        <property name="dateSortie" column="date_sortie" type="timestamp"/>
        
        <subclass name="Voiture" discriminator-value="Voiture">
            <property name="places" column="places" type="int"/>
        </subclass>
        <subclass name="Moto" discriminator-value="Moto">
            <property name="cylindree" column="cylindree" type="int"/>
        </subclass>
    </class>
</hibernate-mapping>
```

**Justification** : Mapping XML évite la pollution du code avec des annotations.

#### 4.4.3 Requête avec Jointure (Chargement Optimisé)

```java
public Map<String, Timestamp[]> getAllVehiclesWithDates() throws ParkingException {
    String sql = "SELECT matricule, date_entree, date_sortie FROM vehicules ORDER BY date_entree DESC";
    Map<String, Timestamp[]> result = new HashMap<>();
    
    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement stmt = conn.prepareStatement(sql);
         ResultSet rs = stmt.executeQuery()) {
        
        while (rs.next()) {
            String matricule = rs.getString("matricule");
            Timestamp[] dates = new Timestamp[2];
            dates[0] = rs.getTimestamp("date_entree");
            dates[1] = rs.getTimestamp("date_sortie"); // NULL si encore présent
            result.put(matricule, dates);
        }
        return result;
        
    } catch (SQLException e) {
        throw new ParkingException("Erreur lors du chargement des dates: " + e.getMessage());
    }
}
```

---

## 5. Interface Utilisateur et Tests

### 5.1 Présentation des Interfaces

#### 5.1.1 Dashboard (Écran d'Accueil)

![Dashboard](docs/screenshots/dashboard.png)

**Fonctionnalités** :
- 📊 Affichage du nombre de places libres / occupées
- 📈 Taux d'occupation en pourcentage
- 🚗 Nombre total de véhicules actifs
- 🎨 Indicateurs visuels colorés (Vert = OK, Rouge = Plein)

#### 5.1.2 Entrée de Véhicule

![Entrée Véhicule](docs/screenshots/entree.png)

**Fonctionnalités** :
- 🆔 Saisie du matricule (validation format)
- 🚗 Sélection du type (Voiture/Moto)
- ✅ Bouton "Enregistrer Entrée"
- ⚠️ Gestion des erreurs (matricule déjà présent)

#### 5.1.3 Sortie de Véhicule

![Sortie Véhicule](docs/screenshots/sortie.png)

**Fonctionnalités** :
- 📋 Liste déroulante des véhicules **actifs uniquement** (date_sortie = NULL)
- 🕐 Calcul automatique de la durée de stationnement
- ✅ Bouton "Enregistrer Sortie"
- 🔄 Actualisation automatique de l'interface

#### 5.1.4 Gestion des Places (100 Places)

![Gestion Places](docs/screenshots/places.png)

**Fonctionnalités** :
- 🅿️ Grille de 100 places (10x10)
- 🟢 Place libre (vert)
- 🔴 Place occupée (rouge) avec matricule
- 🖱️ Clic sur place pour détails

#### 5.1.5 Historique Complet

![Historique](docs/screenshots/historique.png)

**Fonctionnalités** :
- 📜 Tableau avec tous les véhicules (actifs + sortis)
- 📅 Colonnes : Matricule, Type, Date Entrée, Date Sortie, Statut
- 🔍 Filtrage par période
- ✅ Icône verte (Sorti) / 🚗 Icône bleue (Présent)

### 5.2 Scénarios de Test

#### 5.2.1 Tests Nominaux (Cas de Succès)

| Test ID | Scénario | Résultat Attendu | Résultat Obtenu |
|---------|----------|------------------|-----------------|
| T01 | Ajouter véhicule "ABC123" (Voiture) | ✅ Message "Véhicule ajouté" + Actualisation dashboard | ✅ Validé |
| T02 | Sortir véhicule "ABC123" | ✅ date_sortie mis à jour + Place libérée | ✅ Validé |
| T03 | Consulter historique après sortie | ✅ "ABC123" apparaît avec icône verte | ✅ Validé |
| T04 | Relancer application | ✅ 32 véhicules chargés depuis MySQL | ✅ Validé |

#### 5.2.2 Tests d'Erreurs (Cas Limites)

| Test ID | Scénario | Résultat Attendu | Résultat Obtenu |
|---------|----------|------------------|-----------------|
| TE01 | Ajouter véhicule avec matricule vide | ❌ JOptionPane "Veuillez remplir tous les champs" | ✅ Validé |
| TE02 | Ajouter véhicule déjà présent (doublon) | ❌ SQLException + Message d'erreur | ✅ Validé |
| TE03 | Sortir véhicule déjà sorti | ❌ Matricule absent de la liste déroulante | ✅ Validé |
| TE04 | MySQL arrêté lors du lancement | ❌ Message "Impossible de se connecter" | ✅ Validé |

#### 5.2.3 Tests de Persistance (Data Integrity)

| Test ID | Action | Vérification | Résultat |
|---------|--------|--------------|----------|
| TP01 | Ajouter 5 véhicules | Fermer app → Relancer → 5 véhicules présents | ✅ Validé |
| TP02 | Sortir 2 véhicules | Liste "Sortie Véhicule" ne montre que 3 actifs | ✅ Validé |
| TP03 | Docker restart | Données MySQL persistées via volume | ✅ Validé |

---

## 6. Guide de Démarrage

### 6.1 Prérequis

- ✅ **Java JDK 17+** installé
- ✅ **Maven 3.x** installé
- ✅ **Docker Desktop** (pour MySQL)
- ✅ **Git** (optionnel, pour cloner le projet)

### 6.2 Installation Rapide (3 Étapes)

#### Étape 1 : Cloner le Projet

```bash
git clone https://github.com/votre-repo/parking.git
cd parking
```

#### Étape 2 : Démarrer MySQL Docker

```powershell
.\docker-start.ps1
```

**Vérification** :
```powershell
.\docker-test.ps1  # Doit afficher "✅ TOUS LES TESTS RÉUSSIS"
```

#### Étape 3 : Compiler et Lancer l'Application

```powershell
.\run.ps1
```

**OU Double-cliquer** sur `run.bat` depuis Windows Explorer.

### 6.3 Lancement Manuel (Sans Scripts)

```powershell
# 1. Compiler
mvn clean compile

# 2. Lancer
cd target\classes
java -cp ".;C:\Users\lenovo\.m2\repository\com\mysql\mysql-connector-j\8.3.0\mysql-connector-j-8.3.0.jar" com.examen.parking.MainApp
```

### 6.4 Configuration MySQL

**Fichier : DatabaseConnection.java**
```java
private static final String URL = "jdbc:mysql://localhost:3306/parking_db";
private static final String USER = "root";
private static final String PASSWORD = "0645451929azer";
```

**Pour changer vers Hibernate**, modifier `VehiculeService.java` :
```java
// Ligne 15 : Changer de
private IDao<Vehicule> vehiculeDao = new VehiculeDaoJdbc();

// À
private IDao<Vehicule> vehiculeDao = new VehiculeDaoHibernate();
```

### 6.5 Scripts de Gestion

| Script | Commande | Description |
|--------|----------|-------------|
| **Démarrage complet** | `.\run.ps1` | Compile + Lance l'application |
| **Recompilation** | `.\run.ps1 -Clean` | Nettoie + Recompile + Lance |
| **Sans compilation** | `.\run.ps1 -NoCompile` | Lance directement |
| **MySQL Docker Start** | `.\docker-start.ps1` | Démarre MySQL conteneurisé |
| **MySQL Docker Stop** | `.\docker-stop.ps1` | Arrête MySQL |
| **Test Connexion** | `.\docker-test.ps1` | Vérifie 8 points critiques |

---

## 7. Conclusion et Perspectives

### 7.1 Bilan Technique

#### Objectifs Atteints ✅

- ✅ **Persistance totale** : Les données survivent aux redémarrages
- ✅ **Soft Delete** : Historique complet des véhicules préservé
- ✅ **Architecture Flexible** : Support JDBC + Hibernate en parallèle
- ✅ **Observer Pattern** : Synchronisation automatique des UI
- ✅ **Docker MySQL** : Déploiement simplifié avec scripts automatisés
- ✅ **Interface Ergonomique** : 6 panels distincts avec indicateurs visuels
- ✅ **Génération de Tickets** : PDF avec QR codes

#### Défis Relevés 🎯

1. **Gestion des Timestamps NULL** : Implémentation du soft delete avec `date_sortie = NULL`
2. **Filtrage des Véhicules Actifs** : Distinction entre véhicules présents et sortis
3. **Coexistence JDBC/Hibernate** : Interface générique `IDao<T>` pour abstraction
4. **Synchronisation UI** : Pattern Observer pour actualisation automatique

### 7.2 Compétences Acquises

#### Techniques 🛠️
- Maîtrise de **JDBC** avec PreparedStatement et gestion des transactions
- Implémentation de **Hibernate ORM** avec mapping XML (sans annotations)
- Conception de **Design Patterns** (Singleton, DAO, Observer, Soft Delete)
- **Dockerisation** de services (MySQL avec volumes persistants)
- Architecture **MVC en couches** avec séparation claire des responsabilités

#### Gestion de Projet 📋
- Utilisation de **Maven** pour la gestion des dépendances
- Écriture de **scripts PowerShell** pour l'automatisation
- Gestion des **conflits de versions** (MySQL Connector 8.x, Hibernate 5.6.x)
- Documentation technique complète (README, guides, commentaires)

### 7.3 Difficultés Rencontrées et Solutions

| Problème | Cause | Solution Adoptée |
|----------|-------|------------------|
| **Données non persistées** | Véhicules supprimés au lieu de marqués sortis | Implémentation du pattern Soft Delete avec `date_sortie` |
| **Véhicules sortis toujours affichés** | Pas de filtrage sur `date_sortie = NULL` | Ajout de filtres dans `ExitVehiclePanel` et `ParkingSpotPanel` |
| **Erreur de compilation MainApp** | Fichier corrompu à la racine | Suppression du fichier erroné, conservation de `src/main/java/` |
| **Classpath complexe** | Chemin MySQL Connector trop long | Création de script `run.ps1` avec classpath automatique |
| **MySQL non démarré** | Installation locale conflictuelle | Dockerisation complète avec `docker-compose.yml` |

### 7.4 Perspectives et Améliorations Futures

#### Court Terme (1 mois) 🚀

- 🔐 **Authentification** : Login/Password pour sécuriser l'accès
- 💰 **Calcul Tarifaire** : Système de tarification dynamique (heure, jour, abonnement)
- 📧 **Notifications** : Email automatique à la sortie du véhicule
- 🔍 **Recherche Avancée** : Filtrage multi-critères dans l'historique

#### Moyen Terme (3 mois) 🌟

- 🌐 **Version Web** : Migration vers Spring Boot + REST API
- 📱 **Application Mobile** : Interface Android/iOS pour gardiens
- 📊 **Reporting Avancé** : Génération de rapports PDF (revenus, occupation)
- ⚡ **Cache Redis** : Amélioration des performances (données en mémoire)

#### Long Terme (6 mois) 🎯

- 🤖 **Intelligence Artificielle** : Prédiction de l'occupation future
- 🎥 **Reconnaissance de Plaques** : OCR avec caméras IP
- 💳 **Paiement en Ligne** : Intégration Stripe/PayPal
- ☁️ **Cloud Deployment** : Déploiement sur AWS/Azure avec Kubernetes

### 7.5 Retour d'Expérience Personnel

> *"Ce projet m'a permis de comprendre l'importance de l'architecture logicielle. Le choix initial du pattern DAO s'est révélé crucial lorsque nous avons dû intégrer Hibernate en parallèle de JDBC. La séparation en couches a facilité cette transition sans modifier le code existant."*

> *"La dockerisation de MySQL a résolu de nombreux problèmes d'environnement. Plus besoin d'installer MySQL localement, tous les développeurs travaillent sur la même version avec les mêmes données."*

> *"Le pattern Observer pour la synchronisation UI est élégant : un changement dans un panel (entrée de véhicule) met automatiquement à jour le dashboard, la grille de places et l'historique sans code dupliqué."*

---

### Outils Utilisés

- [Maven Central Repository](https://mvnrepository.com/) - Recherche de dépendances Maven
- [MySQL Workbench](https://www.mysql.com/products/workbench/) - Modélisation de la base de données
- [StarUML](https://staruml.io/) - Diagrammes UML
- [Docker Hub - MySQL Image](https://hub.docker.com/_/mysql) - Image Docker MySQL

---

## 📞 Contact et Support

**Développé par :**  
🎓 Soulaimane El younessi 
📧 Email : [soulaimaneelyounessi.10@gmail.com]
🔗 GitHub : [github.com/DEVBSOUL]

**Encadré par :**  
👨‍🏫 Professeur Java Avancé - EMSI

**Année Universitaire :** 2025-2026

---

<div align="center">
  
**🚗 Parking Management System - Java Avancé 2026 🚗**

[![Java](https://img.shields.io/badge/Java-17-red.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.3-blue.svg)](https://www.mysql.com/)
[![Hibernate](https://img.shields.io/badge/Hibernate-5.6-yellow.svg)](https://hibernate.org/)
[![Docker](https://img.shields.io/badge/Docker-Latest-blue.svg)](https://www.docker.com/)
[![Maven](https://img.shields.io/badge/Maven-3.13-red.svg)](https://maven.apache.org/)

*Made with ❤️ by EMSI Students*

</div>
