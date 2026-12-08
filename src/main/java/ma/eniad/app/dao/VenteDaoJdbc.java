package ma.eniad.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.sql.DataSource;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class VenteDaoJdbc implements VenteDao {
    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public void enregistrer(long produitId, int quantite) {
        String sql = "INSERT INTO vente (produit_id, quantite, prix_unitaire) "
                + "SELECT id, ?, prix FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setInt(1, quantite);
            requete.setLong(2, produitId);
            if (requete.executeUpdate() != 1) {
                throw new DonneesException("Le produit n'existe plus.");
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible d'enregistrer la vente.", e);
        }
    }

    @Override
    public long compterPourProduit(long produitId) {
        String sql = "SELECT COUNT(*) FROM vente WHERE produit_id = ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, produitId);
            try (ResultSet resultat = requete.executeQuery()) {
                resultat.next();
                return resultat.getLong(1);
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de compter les ventes du produit.", e);
        }
    }
}
