# TP 3 — Réponses aux questions

### Question 1 : Pourquoi utilise-t-on forward quand le login échoue et sendRedirect quand il réussit ?

On utilise `forward()` quand le login échoue parce qu'on veut rester sur la même requête pour afficher le message d'erreur et garder le login saisi.

Par contre, quand le login réussit, on utilise `sendRedirect()` pour envoyer l'utilisateur vers le dashboard avec une nouvelle requête.

### Question 2 : Que se passe-t-il si l'utilisateur appuie sur F5 après avoir ajouté un produit ?

Si on utilise `forward()`, le navigateur peut renvoyer les données du formulaire quand on actualise la page, donc le produit risque d'être ajouté une deuxième fois.

Avec `sendRedirect()`, on est redirigé vers la liste des produits avec une requête GET. Donc si on actualise, le produit ne sera pas ajouté encore une fois.

Cette méthode s'appelle **PRG (Post/Redirect/Get)**.

### Question 3 : Quelle est la différence entre `${produit.nom}` et `<c:out>` ?

Avec `${produit.nom}`, si le nom contient du code HTML ou JavaScript, le navigateur peut l'interpréter et l'exécuter.

Par contre, avec `<c:out>`, les caractères spéciaux sont échappés, donc le code sera affiché comme un simple texte.

C'est pour ça qu'on utilise `<c:out>` pour éviter les attaques XSS.

### Question 4 : Quel est l'avantage d'utiliser un filtre ? Donnez deux autres utilisations.

L'avantage du filtre est qu'on peut vérifier si l'utilisateur est connecté dans un seul endroit au lieu de répéter le même code dans chaque servlet.

Cela rend le code plus simple et plus facile à modifier.

On peut aussi utiliser les filtres pour :
- Gérer l'encodage des requêtes, par exemple UTF-8.
- Enregistrer les informations des requêtes dans des logs.

# TP 4 — Réponses aux questions

### Question 1 : Qu'est-ce qui a changé depuis le TP3 ?

`ProduitDAO` est remplacée par l'interface `ProduitDao` et ses deux implémentations : `ProduitDaoMemoire` et `ProduitDaoJdbc`. `AppInitListener` choisit le DAO JDBC et `ProduitServlet` utilise les méthodes de l'interface. On ajoute aussi la fabrique de connexion, les exceptions et les classes pour la vente.

Le modèle `Produit`, les JSP de connexion, du dashboard et du formulaire produit gardent leur fonctionnement. `list.jsp` reçoit la recherche, le tri et le formulaire de vente. Le filtre protège aussi `/ventes`. La logique de connexion reste identique.

Avec MVC, changer le stockage ne demande pas de refaire les pages ni la logique HTTP. L'interface DAO permet au contrôleur d'utiliser les produits sans connaître la façon dont ils sont enregistrés.

### Question 2 : Pourquoi pas ORDER BY ? et comment éviter l'injection ?

Un `?` représente une valeur, pas un nom de colonne ni un mot-clé SQL. `ORDER BY ?` ne permet donc pas de choisir la colonne de tri attendue.

On accepte seulement `nom`, `prix`, `prix_desc` et `stock`. Chaque valeur correspond à une clause de tri écrite dans le DAO. Une autre valeur utilise le tri par nom. Le texte reçu dans l'URL n'est jamais ajouté directement à la requête.

La recherche utilise `LIKE ?` avec un `PreparedStatement`. Le texte `' OR '1'='1` est traité comme une partie du nom recherché et ne transforme pas la condition SQL. Avec les produits de départ, la recherche ne renvoie aucun produit.

### Question 3 : Que devient le stock si l'INSERT échoue ?

Avec `setAutoCommit(false)`, la diminution du stock et l'ajout dans `vente` font partie de la même transaction. Si on écrit `ventes` au lieu de `vente`, l'INSERT échoue et `rollback()` annule la diminution du stock. Le stock garde sa valeur de départ.

Sans désactiver l'autocommit, l'UPDATE est validé immédiatement. L'INSERT échoue ensuite, mais le stock reste diminué sans vente enregistrée. Une transaction permet de valider les deux écritures ensemble ou de les annuler ensemble.

### Question 4 : Pourquoi garder le prix unitaire dans vente ?

Le prix d'un produit peut changer après la vente. On garde donc le prix appliqué au moment de la vente dans `prix_unitaire`. Sinon, une modification du prix du produit changerait aussi le montant calculé pour les anciennes ventes.

# TP 5 — Réponses aux questions

### Question 1 : Pourquoi injecter CatalogueService avec @EJB ?

Avec `new CatalogueService()`, on crée un objet Java directement. Le conteneur ne réalise pas les injections : les DAO restent à `null`. Les transactions et le cycle de vie EJB ne sont pas gérés non plus.

Avec `@EJB`, la servlet reçoit une référence vers le service géré par TomEE. Les appels passent par le conteneur, qui applique les injections et les transactions.

### Question 2 : Où sont passés commit et rollback ?

Dans le TP4, le DAO ouvrait une connexion et gérait lui-même la transaction. Dans le TP5, `VenteService.vendre()` diminue le stock puis enregistre la vente, sans appeler `commit()` ni `rollback()`.

Les EJB utilisent par défaut le mode `REQUIRED`. TomEE démarre une transaction si nécessaire et la valide à la fin de l'appel. Une exception qui demande un rollback entraîne son annulation.

Les deux DAO utilisent une DataSource avec `JtaManaged = true`. Même s'ils ouvrent chacun une connexion, TomEE les rattache au même contexte JTA. Quand `PanierService.commander()` appelle plusieurs fois `VenteService`, toutes les ventes participent donc à la transaction de la commande.

### Question 3 : Quel est le rôle de @ApplicationException ?

`RegleMetierException` est une exception non vérifiée. Avec `@ApplicationException(rollback = true)`, le conteneur la transmet à la servlet comme une exception métier et annule la transaction. Cette règle s'applique aussi à `StockInsuffisantException`, qui en hérite.

Sans l'annotation, elle est traitée comme une exception système. Lors du test sur TomEE, la servlet reçoit `jakarta.ejb.EJBException`, dont la cause est `StockInsuffisantException`. Le conteneur annule la transaction et peut supprimer l'instance du bean concerné.

Une exception vérifiée qui étend `Exception`, sans annotation, est une exception d'application qui ne demande pas de rollback par défaut. Dans un panier, les premières ventes pourraient alors être validées malgré le refus d'une ligne suivante. L'annotation avec `rollback = true` évite cette commande partielle.

### Question 4 : Pourquoi créer le panier par session HTTP ?

Une servlet est partagée par plusieurs utilisateurs. Si elle recevait un seul `PanierService` Stateful dans un champ `@EJB`, les utilisateurs passeraient par la même référence et pourraient partager le même panier.

La recherche JNDI crée une référence Stateful pour chaque session HTTP. On la garde dans la session pour retrouver le même panier aux requêtes suivantes. Deux sessions avec des cookies distincts ont donc des paniers indépendants, même si elles utilisent le même compte de connexion.

Après une commande réussie, `@Remove` supprime le bean et la servlet retire sa référence de la session. Si la commande est refusée, `retainIfException = true` conserve le bean et ses lignes pour permettre de corriger le panier.
