-- ═══════════════════════════════════════════════════════════════════════════
-- Script d'initialisation MySQL Docker - Parking Management System
-- ═══════════════════════════════════════════════════════════════════════════

-- Création de la base de données (si elle n'existe pas déjà)
CREATE DATABASE IF NOT EXISTS parking_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE parking_db;

-- ═══════════════════════════════════════════════════════════════════════════
-- Table: vehicules
-- ═══════════════════════════════════════════════════════════════════════════

CREATE TABLE IF NOT EXISTS vehicules (
    matricule VARCHAR(50) PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    date_entree TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_sortie TIMESTAMP NULL,
    INDEX idx_type (type),
    INDEX idx_date_sortie (date_sortie)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ═══════════════════════════════════════════════════════════════════════════
-- Table: parking_tickets (optionnel)
-- ═══════════════════════════════════════════════════════════════════════════

CREATE TABLE IF NOT EXISTS parking_tickets (
    ticket_id INT AUTO_INCREMENT PRIMARY KEY,
    matricule VARCHAR(50) NOT NULL,
    type VARCHAR(50) NULL,
    entry_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    exit_time TIMESTAMP NULL,
    amount DECIMAL(10,2) DEFAULT 0.00,
    status VARCHAR(20) DEFAULT 'ACTIVE',
    INDEX idx_matricule (matricule),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ═══════════════════════════════════════════════════════════════════════════
-- Données de test (optionnel - décommentez si nécessaire)
-- ═══════════════════════════════════════════════════════════════════════════

-- INSERT INTO vehicules (matricule, type) VALUES
-- ('TEST-001', 'Voiture'),
-- ('TEST-002', 'Moto'),
-- ('TEST-003', 'Voiture');

-- ═══════════════════════════════════════════════════════════════════════════
-- Droits utilisateur
-- ═══════════════════════════════════════════════════════════════════════════

-- Donner tous les droits à l'utilisateur parking_user sur parking_db
GRANT ALL PRIVILEGES ON parking_db.* TO 'parking_user'@'%';
FLUSH PRIVILEGES;

SELECT '✅ Base de données parking_db initialisée avec succès!' AS STATUS;
