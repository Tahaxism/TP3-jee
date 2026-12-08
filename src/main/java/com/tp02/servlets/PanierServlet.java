package com.tp02.servlets;

import java.io.IOException;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.app.service.PanierService;
import ma.eniad.app.service.RegleMetierException;

@WebServlet("/panier")
public class PanierServlet extends HttpServlet {

    private PanierService getPanier(HttpSession session) throws ServletException {
        synchronized (session) {
            PanierService panier = (PanierService) session.getAttribute("panier");
            if (panier == null) {
                try {
                    InitialContext contexte = new InitialContext();
                    try {
                        panier = (PanierService) contexte.lookup("java:module/PanierService");
                    } finally {
                        contexte.close();
                    }
                    session.setAttribute("panier", panier);
                } catch (NamingException e) {
                    throw new ServletException("Impossible de créer le panier.", e);
                }
            }
            return panier;
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PanierService panier = getPanier(req.getSession());
        req.setAttribute("lignes", panier.getLignes());
        req.setAttribute("total", panier.getTotal());
        req.getRequestDispatcher("/WEB-INF/views/panier.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        try {
            PanierService panier = getPanier(session);
            String action = req.getParameter("action");
            if ("ajouter".equals(action)) {
                long produitId = Long.parseLong(req.getParameter("produitId"));
                int quantite = Integer.parseInt(req.getParameter("quantite"));
                panier.ajouter(produitId, quantite);
                session.setAttribute("flash", "Produit ajouté au panier.");
            } else if ("retirer".equals(action)) {
                panier.retirer(Long.parseLong(req.getParameter("produitId")));
                session.setAttribute("flash", "Produit retiré du panier.");
            } else if ("commander".equals(action)) {
                panier.commander();
                session.removeAttribute("panier");
                session.setAttribute("flash", "Commande enregistrée avec succès.");
            } else {
                session.setAttribute("flash", "Action inconnue.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flash", "Choisissez un produit et une quantité entière positive.");
        } catch (RegleMetierException e) {
            session.setAttribute("flash", e.getMessage());
        }

        resp.sendRedirect(req.getContextPath() + "/panier");
    }
}
