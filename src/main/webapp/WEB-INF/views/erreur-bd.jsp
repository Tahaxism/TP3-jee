<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Erreur de base de données</title>
</head>
<body>
    <h1>Base de données indisponible</h1>
    <p>Impossible de terminer l'opération. Vérifiez que MySQL est démarré puis réessayez.</p>
    <a href="${pageContext.request.contextPath}/produits">Retour aux produits</a>
</body>
</html>
