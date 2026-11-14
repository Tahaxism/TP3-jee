<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>Dashboard</title>
</head>
<body>

    <h1>Bienvenue ${user}</h1><br>
    <a href="${pageContext.request.contextPath}/produits">Produits</a> <br>
    <a href="${pageContext.request.contextPath}/logout">Se Deconnecter</a>

</body>
</html>