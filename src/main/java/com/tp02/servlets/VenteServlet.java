package com.tp02.servlets;

import java.io.IOException;

import jakarta.ejb.EJB;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.app.service.RegleMetierException;
import ma.eniad.app.service.VenteService;

@WebServlet("/ventes")
public class VenteServlet extends HttpServlet {

    @EJB
    private VenteService ventes;

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();

        try {
            long produitId = Long.parseLong(req.getParameter("produitId"));
            int quantite = Integer.parseInt(req.getParameter("quantite"));
            if (produitId <= 0 || quantite <= 0) {
                session.setAttribute("flash", "Choisissez un produit et une quantité entière positive.");
            } else {
                try {
                    ventes.vendre(produitId, quantite);
                    session.setAttribute("flash", "Vente enregistrée avec succès.");
                } catch (RegleMetierException e) {
                    session.setAttribute("flash", e.getMessage());
                }
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flash", "Choisissez un produit et une quantité entière positive.");
        }

        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
