-- 1. Sauvegarde des données existantes
CREATE TABLE IF NOT EXISTS backup_utilisateurs AS SELECT * FROM utilisateurs;
CREATE TABLE IF NOT EXISTS backup_salles AS SELECT * FROM salles;
CREATE TABLE IF NOT EXISTS backup_reservations AS SELECT * FROM reservations;
CREATE TABLE IF NOT EXISTS backup_equipements AS SELECT * FROM equipements;
CREATE TABLE IF NOT EXISTS backup_salle_equipement AS SELECT * FROM salle_equipement;

-- 2. Ajout de nouvelles colonnes
ALTER TABLE utilisateurs ADD COLUMN IF NOT EXISTS departement VARCHAR(100);
ALTER TABLE salles ADD COLUMN IF NOT EXISTS numero VARCHAR(20), ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE equipements ADD COLUMN IF NOT EXISTS reference VARCHAR(50), ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS statut VARCHAR(20) DEFAULT 'CONFIRMEE', ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- 3. Mise à jour des données
UPDATE salles SET numero = CONCAT('N-', id) WHERE numero IS NULL;
UPDATE reservations SET statut = 'CONFIRMEE' WHERE statut IS NULL;

-- 4. Création des index
CREATE INDEX idx_reservation_dates ON reservations(date_debut, date_fin);
CREATE INDEX idx_reservation_statut ON reservations(statut);
CREATE INDEX idx_salle_capacite ON salles(capacite);
CREATE INDEX idx_salle_batiment_etage ON salles(batiment, etage);

-- 5. Création de contraintes
ALTER TABLE reservations ADD CONSTRAINT check_dates_coherentes CHECK (date_fin > date_debut);

-- 6. Création d'une vue
CREATE OR REPLACE VIEW vue_reservations_completes AS
SELECT r.id, r.date_debut, r.date_fin, r.motif, r.statut, u.nom AS nom_utilisateur, s.nom AS nom_salle
FROM reservations r JOIN utilisateurs u ON r.utilisateur_id = u.id JOIN salles s ON r.salle_id = s.id;

-- 7. Version de la base de données
CREATE TABLE IF NOT EXISTS db_version (
                                          id INT PRIMARY KEY,
                                          version VARCHAR(10),
    date_mise_a_jour TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );
INSERT INTO db_version (id, version) VALUES (1, '2.0') ON DUPLICATE KEY UPDATE version = '2.0';