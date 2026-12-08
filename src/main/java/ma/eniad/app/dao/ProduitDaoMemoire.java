package ma.eniad.app.dao;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.tp02.model.Produit;

public class ProduitDaoMemoire implements ProduitDao {
    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong();

    public ProduitDaoMemoire() {
        creer(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));
        creer(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));
    }

    @Override
    public List<Produit> trouverTous() {
        return rechercher(null, null);
    }

    @Override
    public List<Produit> rechercher(String motCle, String tri) {
        String recherche = motCle == null ? "" : motCle.trim().toLowerCase(Locale.ROOT);
        List<Produit> liste = new ArrayList<>();
        for (Produit produit : produits.values()) {
            if (produit.getNom().toLowerCase(Locale.ROOT).contains(recherche)) {
                liste.add(produit);
            }
        }

        Comparator<Produit> comparateur;
        if ("prix".equals(tri)) {
            comparateur = Comparator.comparing(Produit::getPrix);
        } else if ("prix_desc".equals(tri)) {
            comparateur = Comparator.comparing(Produit::getPrix).reversed();
        } else if ("stock".equals(tri)) {
            comparateur = Comparator.comparingInt(Produit::getStock);
        } else {
            comparateur = Comparator.comparing(Produit::getNom, String.CASE_INSENSITIVE_ORDER);
        }
        liste.sort(comparateur.thenComparing(Produit::getId));
        return liste;
    }

    @Override
    public Optional<Produit> trouverParId(long id) {
        return Optional.ofNullable(produits.get(id));
    }

    @Override
    public Produit creer(Produit produit) {
        produit.setId(sequence.incrementAndGet());
        produits.put(produit.getId(), produit);
        return produit;
    }

    @Override
    public void modifier(Produit produit) {
        if (produit.getId() == null || produits.replace(produit.getId(), produit) == null) {
            throw new DonneesException("Le produit n'existe plus.");
        }
    }

    @Override
    public void supprimer(long id) {
        produits.remove(id);
    }
}
