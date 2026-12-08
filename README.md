# TP4 — Persistance JDBC

Suite du TP3 : les produits sont enregistrés dans MySQL et les ventes mettent à jour le stock dans une transaction.

Prérequis : Java 17 ou plus, Maven, MySQL 8 ou plus et Tomcat 10.1.

1. Exécuter `sql/boutique.sql` avec le compte root de MySQL. Le script recrée les tables et les quatre produits de départ.
2. Copier `src/main/resources/db.properties.example` vers `src/main/resources/db.properties`, puis adapter l'URL et les identifiants si nécessaire. Ce fichier est ignoré par Git.
3. Exécuter `mvn clean package`.
4. Déployer `target/tp4.war` dans Tomcat 10.1 et ouvrir `http://localhost:8080/tp4/`.

Dans Eclipse, importer le dossier comme projet Maven, puis l'ajouter au serveur Tomcat 10.1.

Connexion au site : utilisateur `admin`, mot de passe `password`.

Le catalogue permet d'ajouter, modifier, rechercher, trier et supprimer des produits. Le formulaire Vendre enregistre la vente et diminue le stock. Un produit déjà vendu ne peut pas être supprimé.

Les réponses aux questions des TP3 et TP4 sont dans `REPONSES.md`.
