-- Optionnel : quelques donnees pour essayer (a executer une seule fois, base vide)
USE freelance_db;
SET NAMES utf8mb4;

INSERT INTO client (id, nom, email, telephone) VALUES
(1, 'Atlas Shop', 'contact@atlasshop.example', '0600000001'),
(2, 'Riad Zitoun', 'info@riadzitoun.example', '0600000002');

INSERT INTO projet (id, nom, description, budget, statut, date_limite, client_id) VALUES
(1, 'Site e-commerce', 'Boutique en ligne', 15000, 'En cours', '2027-02-15', 1),
(2, 'Application de réservation', 'Réservation de chambres', 9000, 'En attente', '2027-04-01', 2);

INSERT INTO transactions (type, montant, date_transaction, description, projet_id) VALUES
('Revenu', 5000, '2026-12-01', 'Acompte', 1),
('Depense', 350.50, '2026-12-03', 'Hébergement', 1),
('Depense', 120, '2026-12-10', 'Abonnement internet', NULL);
