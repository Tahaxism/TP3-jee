# TP5 — Couche métier avec EJB

Suite du TP4 : les servlets utilisent des services EJB, les transactions sont gérées par TomEE et chaque utilisateur possède son panier.

Prérequis : Java 17 ou plus, Maven, MySQL 8 ou plus et TomEE 10.3.0 WebProfile.

1. Télécharger `apache-tomee-10.3.0-webprofile.zip` sur le [site TomEE](https://tomee.apache.org/download.html) et le décompresser.
2. Pour une nouvelle base, exécuter `sql/boutique.sql` avec le compte root de MySQL. Ce script recrée les tables et les quatre produits de départ. Pour garder les données du TP4, réutiliser directement la base `boutique` existante.
3. Copier `mysql-connector-j-9.1.0.jar` dans le dossier `lib` de TomEE. Après un build Maven, il se trouve dans `.m2/repository/com/mysql/mysql-connector-j/9.1.0/` du dossier utilisateur.
4. Adapter si nécessaire l'URL, l'utilisateur et le mot de passe dans `src/main/webapp/WEB-INF/resources.xml`. La configuration utilise MySQL sur le port 3306 avec le compte `boutique`.
5. Exécuter `mvn clean package`, puis déployer `target/tp5.war` dans le dossier `webapps` de TomEE.
6. Démarrer TomEE avec `bin/startup.bat` et ouvrir `http://localhost:8080/tp5/`.

Dans Eclipse, importer le dossier comme projet Maven. Utiliser l'adaptateur Apache Tomcat v10.1 en choisissant le dossier d'installation de TomEE.

Connexion au site : utilisateur `admin`, mot de passe `password`.

Le catalogue conserve les fonctions du TP4. Le bouton « Au panier » ajoute un produit au panier de la session. Une commande vend toutes les lignes ensemble : si un stock est insuffisant, aucune vente n'est validée et le panier est conservé.

Les réponses aux questions des TP3, TP4 et TP5 sont dans `REPONSES.md`.
