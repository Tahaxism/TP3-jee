
package com.tp02.servlets;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/inscription")
public class InscriptionServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        // Afficher le formulaire
        resp.sendRedirect(req.getContextPath() + "/formulaire.html");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        req.setCharacterEncoding("UTF-8");

        String nom = req.getParameter("nom");
        String email = req.getParameter("email");
        String ageStr = req.getParameter("age");

        // Validation du nom
        if (nom == null || nom.isEmpty()) {
            resp.sendRedirect("?erreur=nom_vide");
            return;
        }

        // Validation de l'email
        if (email == null || !email.contains("@")) {
            resp.sendRedirect("?erreur=email_invalide");
            return;
        }

        // Validation de l'âge
        int age = 0;
        try {
            age = Integer.parseInt(ageStr);

            if (age < 18) {
                resp.sendRedirect("?erreur=age_min");
                return;
            }

        } catch (NumberFormatException e) {
            resp.sendRedirect("?erreur=age_invalide");
            return;
        }

        // Créer l'utilisateur (fictif)
        HttpSession session = req.getSession();
        session.setAttribute("utilisateur", nom);

        resp.sendRedirect(req.getContextPath() + "/succes");
    }
}
