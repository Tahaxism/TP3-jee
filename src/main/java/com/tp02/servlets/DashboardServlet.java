package com.tp02.servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;

import jakarta.servlet.annotation.WebServlet;

import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.http.HttpServletRequest;

import jakarta.servlet.http.HttpServletResponse;

import jakarta.servlet.http.HttpSession;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if(session != null) {

            String user = (String) session.getAttribute("user");

            if (user == null) {
                resp.sendRedirect(req.getContextPath() + "/login");
                return;
            }

            req.setAttribute("user", user);

            req.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(req, resp);

        }else {
            resp.sendRedirect(req.getContextPath() + "/login");
        }

        // resp.setContentType("text/html;charset=UTF-8");
        // resp.getWriter().println(
        //   "<h1>Dashboard de " + user + "</h1>"
        //);

    }

}