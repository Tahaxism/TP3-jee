package com.tp02.listener;

import com.tp02.model.ProduitDAO;

import jakarta.servlet.ServletContext;

import jakarta.servlet.ServletContextEvent;

import jakarta.servlet.ServletContextListener;

import jakarta.servlet.annotation.WebListener;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        ProduitDAO dao = new ProduitDAO();
        ServletContext s = sce.getServletContext();
        s.setAttribute("produitDAO",dao);

    }

}