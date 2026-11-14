package com.tp02.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

import com.tp02.model.Produit;
import com.tp02.model.ProduitDAO;

@WebServlet("/produits")
public class ProduitServlet extends HttpServlet {

    private ProduitDAO dao;

    @Override
    public void init() {

        // TODO : récupérer le DAO dans le ServletContext

        dao = (ProduitDAO) getServletContext().getAttribute("produitDAO");

    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        String action = req.getParameter("action");

        if (action == null) {

            req.setAttribute("produits", dao.findAll());

            req.getRequestDispatcher("/WEB-INF/views/produits/list.jsp").forward(req, resp);

        } else if ("new".equals(action)) {

            Produit p = new Produit();

            req.setAttribute("produit", p);

            req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

        } else if ("edit".equals(action)) {

            try {

                Long idP = Long.parseLong(req.getParameter("id"));

                Produit p = dao.findById(idP);

                if (p != null) {

                    req.setAttribute("produit", p);

                    req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

                } else {

                    resp.sendError(404);

                }

            } catch (NumberFormatException e) {

                resp.sendError(404);

            }

        }

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {

        req.setCharacterEncoding("UTF-8");

        String action = req.getParameter("action");

        if ("delete".equals(action)) {

            try {

                Long id = Long.parseLong(req.getParameter("id"));

                dao.delete(id);

                HttpSession sess = req.getSession();

                sess.setAttribute("flash", "Produit supprimé avec succès !");

                resp.sendRedirect(req.getContextPath() + "/produits");

            } catch (NumberFormatException e) {

                resp.sendError(404);

            }

        } else {

            String idStr = req.getParameter("id");

            String nom = req.getParameter("nom");

            String description = req.getParameter("description");

            String prixStr = req.getParameter("prix");

            String stockStr = req.getParameter("stock");

            Map<String, String> erreurs = new HashMap<>();

            // partie nom

            if (nom == null || nom.trim().isEmpty()) {

                erreurs.put("nom", "Le nom est obligatoire");

            } else if (nom.trim().length() > 50 || nom.trim().length() < 2) {

                erreurs.put("nom", "Le nom doit contenir entre 2 et 50 caractères");

            }

            // partie id

            Long id = null;

            if (idStr != null && !idStr.trim().isEmpty()) {

                try {

                    id = Long.parseLong(idStr);

                    if (dao.findById(id) == null) {

                        resp.sendError(404);

                        return;

                    }

                } catch (NumberFormatException e) {

                    resp.sendError(404);

                    return;

                }

            }

            // partie description

            if (description != null && description.length() > 255) {

                erreurs.put("description", "La description ne doit pas dépasser 255 caractères");

            }

            // partie prix

            BigDecimal prix = null;

            if (prixStr == null || prixStr.trim().length() == 0) {

                erreurs.put("prix", "Le prix ne doit pas etre vide");

            } else {

                try {

                    prix = new BigDecimal(prixStr.trim());

                    if (prix.compareTo(BigDecimal.ZERO) <= 0) {

                        erreurs.put("prix", "Le prix est invalide");

                    }

                } catch (NumberFormatException e) {

                    erreurs.put("prix", "La conversion du prix a echoue");

                }

            }

            // partie stock

            int stock = 0;

            if (stockStr != null && !stockStr.trim().isEmpty()) {

                try {

                    stock = Integer.parseInt(stockStr.trim());

                    if (stock < 0) {

                        erreurs.put("stock", "Le stock est invalide");

                    }

                } catch (NumberFormatException e) {

                    erreurs.put("stock", "La conversion du stock a echoue");

                }

            }

            // partie verification de la map

            if (!erreurs.isEmpty()) {

                req.setAttribute("erreurs", erreurs);

                req.setAttribute("idStr", idStr);

                req.setAttribute("prixStr", prixStr);

                req.setAttribute("stockStr", stockStr);

                Produit p = new Produit();

                p.setId(id);

                p.setNom(nom);

                p.setDescription(description);

                req.setAttribute("produit", p);

                req.getRequestDispatcher("/WEB-INF/views/produits/form.jsp").forward(req, resp);

                return;

            }

            Produit p = new Produit(id,nom,description,prix,stock);

            dao.save(p);

            HttpSession sess = req.getSession();

            if(id == null) {

                sess.setAttribute("flash", "Produit ajoute avec succes");

            } else {

                sess.setAttribute("flash", "Produit modifie avec succes");

            }

            resp.sendRedirect(req.getContextPath() + "/produits");

        }

    }

}