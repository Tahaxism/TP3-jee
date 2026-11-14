package com.tp02.servlets;

import java.io.IOException;

import org.apache.catalina.valves.rewrite.RewriteCond;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws IOException,ServletException {

        // resp.sendRedirect(req.getContextPath() + "/login.html");

        req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);

    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException,ServletException {

        String username = req.getParameter("username");

        String password = req.getParameter("password");

        // Vérifier les identifiants

        if ("admin".equals(username) && "password".equals(password)) {

            HttpSession session = req.getSession();

            session.setAttribute("user", username);

            session.setMaxInactiveInterval(30 * 60); // 30 min

            resp.sendRedirect(req.getContextPath() + "/dashboard");

        } else {

            // resp.sendRedirect(req.getContextPath() + "/login?erreur=1");

            req.setAttribute("erreur", "Identifiants incorrects!");

            req.setAttribute("username", username);

            req.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(req, resp);

        }

    }

}