
package com.tp02.servlets;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

@WebServlet("/upload")
@MultipartConfig
public class UploadServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws IOException, ServletException {

        Part filePart = req.getPart("file");
        String fileName = Paths.get(filePart.getSubmittedFileName())
                               .getFileName().toString();

        String uploadDir = getServletContext().getRealPath("/uploads");
        Files.createDirectories(Paths.get(uploadDir));

        String uploadPath = Paths.get(uploadDir, fileName).toString();
        filePart.write(uploadPath);
        System.out.println("Chemin du fichier : " + uploadPath);
        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().println("Fichier uploadé : " + fileName);
    }
}
