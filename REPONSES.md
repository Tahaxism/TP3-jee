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