CREATE DATABASE IF NOT EXISTS freelance_db CHARACTER SET utf8mb4;
USE freelance_db;

-- comptes freelance : acces sans cle maitre via code recu par email
-- sel_cle sert a deriver la cle de chiffrement des secrets du compte
CREATE TABLE IF NOT EXISTS freelance (
    id INT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(190) NOT NULL UNIQUE,
    sel VARCHAR(50) NOT NULL,
    sel_cle VARCHAR(50) NOT NULL,
    mot_de_passe VARCHAR(255) NOT NULL,
    code_sel VARCHAR(50),
    code_hash VARCHAR(255),
    code_expire DATETIME,
    actif TINYINT(1) NOT NULL DEFAULT 0,
    date_creation TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- freelance_id NULL = donnees du compte maitre, sinon donnees du compte freelance
CREATE TABLE IF NOT EXISTS client (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    telephone VARCHAR(30),
    freelance_id INT,
    FOREIGN KEY (freelance_id) REFERENCES freelance(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS projet (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    description VARCHAR(255),
    budget DECIMAL(10,2) NOT NULL DEFAULT 0,
    statut VARCHAR(20) NOT NULL,
    date_limite DATE,
    client_id INT,
    freelance_id INT,
    FOREIGN KEY (client_id) REFERENCES client(id) ON DELETE SET NULL,
    FOREIGN KEY (freelance_id) REFERENCES freelance(id) ON DELETE CASCADE
);

-- type = 'Revenu' ou 'Depense'
CREATE TABLE IF NOT EXISTS transactions (
    id INT AUTO_INCREMENT PRIMARY KEY,
    type VARCHAR(10) NOT NULL,
    montant DECIMAL(10,2) NOT NULL,
    date_transaction DATE NOT NULL,
    description VARCHAR(255),
    projet_id INT,
    freelance_id INT,
    FOREIGN KEY (projet_id) REFERENCES projet(id) ON DELETE SET NULL,
    FOREIGN KEY (freelance_id) REFERENCES freelance(id) ON DELETE CASCADE
);

-- valeur est chiffree par l'application (AES), jamais en clair
CREATE TABLE IF NOT EXISTS secret (
    id INT AUTO_INCREMENT PRIMARY KEY,
    titre VARCHAR(100) NOT NULL,
    type VARCHAR(30) NOT NULL,
    identifiant VARCHAR(100),
    valeur TEXT NOT NULL,
    projet_id INT,
    freelance_id INT,
    FOREIGN KEY (projet_id) REFERENCES projet(id) ON DELETE SET NULL,
    FOREIGN KEY (freelance_id) REFERENCES freelance(id) ON DELETE CASCADE
);

-- une seule ligne : sert a verifier le mot de passe maitre
CREATE TABLE IF NOT EXISTS coffre (
    id INT PRIMARY KEY,
    sel VARCHAR(50) NOT NULL,
    controle VARCHAR(255) NOT NULL
);
