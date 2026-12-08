package ma.eniad.app.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import javax.sql.DataSource;

import com.tp02.model.Produit;

import jakarta.annotation.Resource;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ProduitDaoJdbc implements ProduitDao {
    @Resource(name = "jdbc/boutique")
    private DataSource dataSource;

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String ordre = "nom ASC";
        if ("prix".equals(tri)) {
            ordre = "prix ASC";
        } else if ("prix_desc".equals(tri)) {
            ordre = "prix DESC";
        } else if ("stock".equals(tri)) {
            ordre = "stock ASC";
        }

        String sql = "SELECT id, nom, description, prix, stock FROM produit "
                + "WHERE nom LIKE ? ORDER BY " + ordre + ", id ASC";
        List<Produit> produits = new ArrayList<>();
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, "%" + (motCle == null ? "" : motCle.trim()) + "%");
            try (ResultSet resultat = requete.executeQuery()) {
                while (resultat.next()) {
                    produits.add(versProduit(resultat));
                }
            }
            return produits;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de charger les produits.", e);
        }
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        String sql = "SELECT id, nom, description, prix, stock FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, id);
            try (ResultSet resultat = requete.executeQuery()) {
                return resultat.next() ? Optional.of(versProduit(resultat)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de charger le produit.", e);
        }
    }

    @Override
    public Produit creer(Produit produit) {
        String sql = "INSERT INTO produit (nom, description, prix, stock) VALUES (?, ?, ?, ?)";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            requete.setString(1, produit.getNom());
            requete.setString(2, produit.getDescription());
            requete.setBigDecimal(3, produit.getPrix());
            requete.setInt(4, produit.getStock());
            requete.executeUpdate();
            try (ResultSet cles = requete.getGeneratedKeys()) {
                if (!cles.next()) {
                    throw new DonneesException("L'identifiant du produit n'a pas été récupéré.");
                }
                produit.setId(cles.getLong(1));
            }
            return produit;
        } catch (SQLException e) {
            throw new DonneesException("Impossible d'ajouter le produit.", e);
        }
    }

    @Override
    public void modifier(Produit produit) {
        String sql = "UPDATE produit SET nom = ?, description = ?, prix = ?, stock = ? WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, produit.getNom());
            requete.setString(2, produit.getDescription());
            requete.setBigDecimal(3, produit.getPrix());
            requete.setInt(4, produit.getStock());
            requete.setLong(5, produit.getId());
            if (requete.executeUpdate() == 0) {
                throw new DonneesException("Le produit n'existe plus.");
            }
        } catch (SQLException e) {
            throw new DonneesException("Impossible de modifier le produit.", e);
        }
    }

    @Override
    public void supprimer(long id) {
        String sql = "DELETE FROM produit WHERE id = ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setLong(1, id);
            requete.executeUpdate();
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451 || "23000".equals(e.getSQLState())) {
                throw new ContrainteException("Impossible de supprimer un produit déjà vendu.", e);
            }
            throw new DonneesException("Impossible de supprimer le produit.", e);
        }
    }

    private Produit versProduit(ResultSet resultat) throws SQLException {
        return new Produit(resultat.getLong("id"), resultat.getString("nom"),
                resultat.getString("description"), resultat.getBigDecimal("prix"),
                resultat.getInt("stock"));
    }

    @Override
    public boolean diminuerStock(long id, int quantite) {
        if (quantite <= 0) {
            return false;
        }
        String sql = "UPDATE produit SET stock = stock - ? WHERE id = ? AND stock >= ?";
        try (Connection connexion = dataSource.getConnection();
                PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setInt(1, quantite);
            requete.setLong(2, id);
            requete.setInt(3, quantite);
            return requete.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new DonneesException("Impossible de diminuer le stock.", e);
        }
    }
}
