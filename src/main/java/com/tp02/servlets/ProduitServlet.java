package com.tp02.servlets;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.tp02.model.Produit;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import ma.eniad.app.dao.ContrainteException;
import ma.eniad.app.dao.ProduitDao;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDao dao;

    @Override
    public void init() {
        dao = (ProduitDao) getServletContext().getAttribute("produitDao");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String action = req.getParameter("action");

        if (action == null) {
            String q = req.getParameter("q");
            String tri = req.getParameter("tri");
            if (!"prix".equals(tri) && !"prix_desc".equals(tri) && !"stock".equals(tri)) {
                tri = "nom";
            }

            req.setAttribute("q", q);
            req.setAttribute("tri", tri);
            req.setAttribute("produits", dao.rechercher(q, tri));
            req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);

        } else if ("new".equals(action)) {
            req.setAttribute("produit", new Produit());
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

        } else if ("edit".equals(action)) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                Produit produit = dao.trouverParId(id).orElse(null);
                if (produit == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                req.setAttribute("produit", produit);
                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }

        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        if ("delete".equals(req.getParameter("action"))) {
            try {
                long id = Long.parseLong(req.getParameter("id"));
                if (id <= 0 || dao.trouverParId(id).isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                try {
                    dao.supprimer(id);
                    req.getSession().setAttribute("flash", "Produit supprimé avec succès.");
                } catch (ContrainteException e) {
                    req.getSession().setAttribute("flash", e.getMessage());
                }
                resp.sendRedirect(req.getContextPath() + "/produits");
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
            return;
        }

        String idStr = req.getParameter("id");
        String nom = req.getParameter("nom");
        String description = req.getParameter("description");
        String prixStr = req.getParameter("prix");
        String stockStr = req.getParameter("stock");
        Map<String, String> erreurs = new HashMap<>();

        if (nom == null || nom.trim().isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else {
            nom = nom.trim();
            if (nom.length() < 2 || nom.length() > 50) {
                erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères.");
            }
        }

        Long id = null;
        if (idStr != null && !idStr.trim().isEmpty()) {
            try {
                id = Long.parseLong(idStr.trim());
                if (id <= 0 || dao.trouverParId(id).isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
        }

        if (description != null && description.length() > 255) {
            erreurs.put("description", "La description ne doit pas dépasser 255 caractères.");
        }

        BigDecimal prix = null;
        if (prixStr == null || prixStr.trim().isEmpty()) {
            erreurs.put("prix", "Le prix est obligatoire.");
        } else {
            try {
                prix = new BigDecimal(prixStr.trim());
                if (prix.signum() <= 0 || prix.compareTo(new BigDecimal("99999999.99")) > 0
                        || prix.stripTrailingZeros().scale() > 2) {
                    erreurs.put("prix", "Le prix doit être positif, avec au maximum 2 décimales et 8 chiffres avant la virgule.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("prix", "Le prix est invalide.");
            }
        }

        int stock = 0;
        if (stockStr != null && !stockStr.trim().isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr.trim());
                if (stock < 0) {
                    erreurs.put("stock", "Le stock doit être positif ou nul.");
                }
            } catch (NumberFormatException e) {
                erreurs.put("stock", "Le stock est invalide.");
            }
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("idStr", idStr);
            req.setAttribute("prixStr", prixStr);
            req.setAttribute("stockStr", stockStr);
            req.setAttribute("produit", new Produit(id, nom, description, prix, stock));
            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);
            return;
        }

        Produit produit = new Produit(id, nom, description, prix, stock);
        HttpSession session = req.getSession();
        if (id == null) {
            dao.creer(produit);
            session.setAttribute("flash", "Produit ajouté avec succès.");
        } else {
            dao.modifier(produit);
            session.setAttribute("flash", "Produit modifié avec succès.");
        }
        resp.sendRedirect(req.getContextPath() + "/produits");
    }
}
