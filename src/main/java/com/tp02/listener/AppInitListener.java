package com.tp02.listener;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.ProduitDaoJdbc;
import ma.eniad.app.dao.VenteDaoJdbc;

@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ProduitDao dao = new ProduitDaoJdbc();
        ServletContext contexte = sce.getServletContext();
        contexte.setAttribute("produitDao", dao);
        contexte.setAttribute("venteDao", new VenteDaoJdbc());
    }
}
