<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Mon panier</title>
</head>
<body>
    <h1>Mon panier</h1>

    <c:if test="${not empty sessionScope.flash}">
        <p><c:out value="${sessionScope.flash}" /></p>
        <c:remove var="flash" scope="session" />
    </c:if>

    <c:choose>
        <c:when test="${empty lignes}">
            <p>Votre panier est vide.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                    <tr>
                        <th>Produit</th>
                        <th>Prix unitaire</th>
                        <th>Quantité</th>
                        <th>Sous-total</th>
                        <th>Action</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="ligne" items="${lignes}">
                        <tr>
                            <td><c:out value="${ligne.produit.nom}" /></td>
                            <td><fmt:formatNumber value="${ligne.produit.prix}" minFractionDigits="2" maxFractionDigits="2" /></td>
                            <td><c:out value="${ligne.quantite}" /></td>
                            <td><fmt:formatNumber value="${ligne.sousTotal}" minFractionDigits="2" maxFractionDigits="2" /></td>
                            <td>
                                <form action="${ctx}/panier" method="post">
                                    <input type="hidden" name="action" value="retirer">
                                    <input type="hidden" name="produitId" value="${ligne.produit.id}">
                                    <button type="submit">Retirer</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
            <p>Total : <fmt:formatNumber value="${total}" minFractionDigits="2" maxFractionDigits="2" /></p>
            <form action="${ctx}/panier" method="post">
                <input type="hidden" name="action" value="commander">
                <button type="submit">Commander</button>
            </form>
        </c:otherwise>
    </c:choose>

    <p><a href="${ctx}/produits">Retour au catalogue</a></p>
</body>
</html>
