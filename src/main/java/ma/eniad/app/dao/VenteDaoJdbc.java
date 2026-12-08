package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class VenteDaoJdbc implements VenteDao {
    @Override
    public void vendre(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new DonneesException("La quantité doit être positive.");
        }

        try (Connection connexion = FabriqueConnexion.getConnexion()) {
            connexion.setAutoCommit(false);
            try {
                BigDecimal prix;
                String selection = "SELECT prix, stock FROM produit WHERE id = ? FOR UPDATE";
                try (PreparedStatement requete = connexion.prepareStatement(selection)) {
                    requete.setLong(1, produitId);
                    try (ResultSet resultat = requete.executeQuery()) {
                        if (!resultat.next()) {
                            throw new DonneesException("Le produit n'existe plus.");
                        }
                        if (resultat.getInt("stock") < quantite) {
                            throw new StockInsuffisantException("Stock insuffisant pour cette quantité.");
                        }
                        prix = resultat.getBigDecimal("prix");
                    }
                }

                String modification = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
                try (PreparedStatement requete = connexion.prepareStatement(modification)) {
                    requete.setInt(1, quantite);
                    requete.setLong(2, produitId);
                    requete.setInt(3, quantite);
                    if (requete.executeUpdate() != 1) {
                        throw new StockInsuffisantException("Stock insuffisant pour cette quantité.");
                    }
                }

                String insertion = "INSERT INTO vente (produit_id, quantite, prix_unitaire) VALUES (?, ?, ?)";
                try (PreparedStatement requete = connexion.prepareStatement(insertion)) {
                    requete.setLong(1, produitId);
                    requete.setInt(2, quantite);
                    requete.setBigDecimal(3, prix);
                    requete.executeUpdate();
                }
                connexion.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connexion.rollback();
                } catch (SQLException erreurRollback) {
                    e.addSuppressed(erreurRollback);
                }
                throw e;
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible d'enregistrer la vente.", e);
        }
    }
}
