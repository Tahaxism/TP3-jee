package com.tp02.model;

import java.io.Serializable;
import java.math.BigDecimal;

public class LignePanier implements Serializable {
    private static final long serialVersionUID = 1L;

    private final Produit produit;
    private final int quantite;

    public LignePanier(Produit produit, int quantite) {
        this.produit = produit;
        this.quantite = quantite;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getSousTotal() {
        return produit.getPrix().multiply(BigDecimal.valueOf(quantite));
    }
}
