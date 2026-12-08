package ma.eniad.app.service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.tp02.model.LignePanier;
import com.tp02.model.Produit;

import jakarta.ejb.EJB;
import jakarta.ejb.Remove;
import jakarta.ejb.Stateful;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;

@Stateful
public class PanierService implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Map<Long, LignePanier> lignes = new LinkedHashMap<>();

    @Inject
    private ProduitDao produitDao;

    @EJB
    private VenteService venteService;

    public void ajouter(long produitId, int quantite) {
        if (quantite <= 0) {
            throw new RegleMetierException("La quantité doit être positive.");
        }
        Produit produit = produitDao.trouverParId(produitId)
                .orElseThrow(() -> new RegleMetierException("Le produit n'existe plus."));

        LignePanier ligne = lignes.get(produitId);
        int total = quantite;
        if (ligne != null) {
            try {
                total = Math.addExact(ligne.getQuantite(), quantite);
            } catch (ArithmeticException e) {
                throw new RegleMetierException("La quantité demandée est trop grande.");
            }
        }
        lignes.put(produitId, new LignePanier(produit, total));
    }

    public void retirer(long produitId) {
        lignes.remove(produitId);
    }

    public List<LignePanier> getLignes() {
        return new ArrayList<>(lignes.values());
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (LignePanier ligne : lignes.values()) {
            total = total.add(ligne.getSousTotal());
        }
        return total;
    }

    @Remove(retainIfException = true)
    public void commander() {
        if (lignes.isEmpty()) {
            throw new RegleMetierException("Le panier est vide.");
        }
        for (LignePanier ligne : lignes.values()) {
            venteService.vendre(ligne.getProduit().getId(), ligne.getQuantite());
        }
    }
}
