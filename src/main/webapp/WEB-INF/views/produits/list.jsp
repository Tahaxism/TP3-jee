
<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<c:set var="ctx" value="${pageContext.request.contextPath}" />

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Catalogue des produits</title>
</head>
<body>

    <h1>Catalogue des produits</h1>

    <form action="${ctx}/produits" method="get">
        <label for="q">Nom :</label>
        <input type="search" id="q" name="q" value="${fn:escapeXml(q)}">
        <label for="tri">Trier par :</label>
        <select id="tri" name="tri">
            <option value="nom" ${tri == 'nom' ? 'selected' : ''}>Nom</option>
            <option value="prix" ${tri == 'prix' ? 'selected' : ''}>Prix croissant</option>
            <option value="prix_desc" ${tri == 'prix_desc' ? 'selected' : ''}>Prix décroissant</option>
            <option value="stock" ${tri == 'stock' ? 'selected' : ''}>Stock</option>
        </select>
        <button type="submit">Rechercher</button>
        <a href="${ctx}/produits">Tout afficher</a>
    </form>

    <c:if test="${not empty sessionScope.flash}">
        <p>
            <c:out value="${sessionScope.flash}" />
        </p>
        <c:remove var="flash" scope="session" />
    </c:if>

    <a href="${ctx}/produits?action=new">Ajouter produit</a>
    <a href="${ctx}/panier">Mon panier</a>

    <c:if test="${not empty produits}">
        <table border="1">
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nom</th>
                    <th>Description</th>
                    <th>Prix</th>
                    <th>Stock</th>
                    <th>Actions</th>
                </tr>
            </thead>

            <tbody>
                <c:forEach var="p" items="${produits}">
                    <tr>
                        <td><c:out value="${p.id}" /></td>

                        <td><c:out value="${p.nom}" /></td>

                        <td><c:out value="${p.description}" /></td>

                        <td>
                            <fmt:formatNumber
                                value="${p.prix}"
                                minFractionDigits="2"
                                maxFractionDigits="2" />
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${p.stock == 0}">
                                    <span style="color: red;">
                                        <c:out value="${p.stock}" />
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <c:out value="${p.stock}" />
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <a href="${ctx}/produits?action=edit&amp;id=${p.id}">
                                Modifier
                            </a>

                            <form action="${ctx}/produits"
                                  method="post"
                                  onsubmit="return confirm('Supprimer ce produit ?');">

                                <input type="hidden"
                                       name="action"
                                       value="delete">

                                <input type="hidden"
                                       name="id"
                                       value="${p.id}">

                                <button type="submit">Supprimer</button>
                            </form>

                            <form action="${ctx}/ventes" method="post">
                                <input type="hidden" name="produitId" value="${p.id}">
                                <label for="quantite-${p.id}">Quantité :</label>
                                <input type="number" id="quantite-${p.id}" name="quantite"
                                       min="1" max="2147483647" value="1" required>
                                <button type="submit">Vendre</button>
                            </form>

                            <form action="${ctx}/panier" method="post">
                                <input type="hidden" name="action" value="ajouter">
                                <input type="hidden" name="produitId" value="${p.id}">
                                <label for="panier-quantite-${p.id}">Quantité :</label>
                                <input type="number" id="panier-quantite-${p.id}" name="quantite"
                                       min="1" max="2147483647" value="1" required>
                                <button type="submit">Au panier</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>
    </c:if>

    <c:if test="${empty produits}">
        <p>Aucun produit disponible !</p>
    </c:if>

    <p>
        <a href="${ctx}/dashboard">Retour au tableau de bord</a>
    </p>

</body>
</html>
