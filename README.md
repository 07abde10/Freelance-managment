# Freelance Manager

Application de bureau (Java Swing + MySQL) pour gérer les clients, les projets, l'argent et les secrets d'un développeur freelance.

## Lancer le projet

Il faut Java 17 ou plus, et MySQL 8.

1. Démarrer MySQL et exécuter `sql/base.sql` (avec MySQL Workbench, phpMyAdmin ou la commande `mysql -u root -p < sql/base.sql`).
2. Optionnel : exécuter `sql/donnees_test.sql` pour avoir des exemples.
3. Mettre votre utilisateur et votre mot de passe MySQL dans `src/main/java/util/Connexion.java`.
4. Ouvrir le dossier dans IntelliJ, Eclipse ou NetBeans comme projet Maven (le driver MySQL se télécharge tout seul).
5. Lancer `ui.Main`. Au premier lancement, on choisit le mot de passe maître.

## Structure

| Package | Rôle |
|---|---|
| `model` | Les classes : Client, Projet, Transaction, Secret, Coffre |
| `dao` | Les requêtes SQL. L'interface `DAO<T>` définit le CRUD |
| `service` | Les vérifications, puis l'appel au DAO |
| `ui` | Les fenêtres Swing |
| `util` | La connexion MySQL et le chiffrement |

Trajet d'un ajout : `ProjetPanel` -> `ProjetService` -> `ProjetDAO` -> MySQL

## Les secrets

La valeur d'un secret est chiffrée (AES) avant d'être enregistrée. La clé est calculée à partir du mot de passe maître, qui n'est jamais stocké. Si on l'oublie, on ne peut plus lire les secrets.

Seule la valeur est chiffrée : le titre et l'identifiant restent lisibles dans la base.
