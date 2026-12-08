package ma.eniad.app.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import ma.eniad.app.dao.ProduitDao;
import ma.eniad.app.dao.VenteDao;

@Stateless
public class VenteService {

    @Inject
    private ProduitDao produitDao;

    @Inject
    private VenteDao venteDao;

    public void vendre(long produitId, int quantite) {
        if (produitId <= 0 || quantite <= 0) {
            throw new RegleMetierException("Choisissez un produit et une quantité positive.");
        }
        if (!produitDao.diminuerStock(produitId, quantite)) {
            throw new StockInsuffisantException("Stock insuffisant pour cette quantité.");
        }
        venteDao.enregistrer(produitId, quantite);
    }
}
