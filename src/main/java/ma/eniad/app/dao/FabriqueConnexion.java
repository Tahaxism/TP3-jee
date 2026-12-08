package ma.eniad.app.dao;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabriqueConnexion {
    public static Connection getConnexion() throws SQLException {
        Properties proprietes = new Properties();
        try (InputStream fichier = FabriqueConnexion.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (fichier == null) {
                throw new DonneesException("Le fichier db.properties est introuvable.");
            }
            proprietes.load(fichier);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException e) {
            throw new DonneesException("Impossible de préparer la connexion à MySQL.", e);
        }

        return DriverManager.getConnection(proprietes.getProperty("db.url"),
                proprietes.getProperty("db.user"), proprietes.getProperty("db.password"));
    }
}
