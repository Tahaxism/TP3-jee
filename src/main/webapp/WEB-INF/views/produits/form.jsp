
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<c:set var="prixAffiche" value="${produit.prix}" />
<c:set var="stockAffiche" value="${produit.stock}" />

<c:if test="${not empty erreurs}">
    <c:set var="prixAffiche" value="${prixStr}" />
    <c:set var="stockAffiche" value="${stockStr}" />
</c:if>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Formulaire produit</title>
</head>

<body>

    <c:if test="${empty produit.id}">
        <h1>Ajouter un produit</h1>
    </c:if>

    <c:if test="${not empty produit.id}">
        <h1>Modifier un produit</h1>
    </c:if>

    <form action="${ctx}/produits" method="post">

        <!-- ID uniquement pour une modification -->
        <c:if test="${not empty produit.id}">
            <input type="hidden" name="id" value="${produit.id}">
        </c:if>

        <!-- Nom -->
        <div>
            <label for="nom">Nom :</label>

            <input type="text"
                   id="nom"
                   name="nom"
                   value="${fn:escapeXml(produit.nom)}">

            <c:if test="${not empty erreurs.nom}">
                <p>
                    <c:out value="${erreurs.nom}" />
                </p>
            </c:if>
        </div>

        <!-- Description -->
        <div>
            <label for="description">Description :</label>

            <textarea id="description"
                      name="description"
                      rows="4"
                      cols="40">${fn:escapeXml(produit.description)}</textarea>

            <c:if test="${not empty erreurs.description}">
                <p>
                    <c:out value="${erreurs.description}" />
                </p>
            </c:if>
        </div>

        <!-- Prix -->
        <div>
            <label for="prix">Prix :</label>

            <input type="text"
                   id="prix"
                   name="prix"
                   inputmode="decimal"
                   value="${fn:escapeXml(prixAffiche)}">

            <c:if test="${not empty erreurs.prix}">
                <p>
                    <c:out value="${erreurs.prix}" />
                </p>
            </c:if>
        </div>

        <!-- Stock -->
        <div>
            <label for="stock">Stock :</label>

            <input type="text"
                   id="stock"
                   name="stock"
                   inputmode="numeric"
                   value="${fn:escapeXml(stockAffiche)}">

            <c:if test="${not empty erreurs.stock}">
                <p>
                    <c:out value="${erreurs.stock}" />
                </p>
            </c:if>
        </div>

        <!-- Bouton -->
        <div>
            <button type="submit">Enregistrer</button>
        </div>

    </form>

    <p>
        <a href="${ctx}/produits">Retour au catalogue</a>
    </p>

</body>
</html>
