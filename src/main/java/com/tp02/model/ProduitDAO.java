package com.tp02.model;

import java.math.BigDecimal;

import java.util.ArrayList;

import java.util.Comparator;

import java.util.List;

import java.util.Map;

import java.util.concurrent.ConcurrentHashMap;

import java.util.concurrent.atomic.AtomicLong;

public class ProduitDAO {

    private final Map<Long, Produit> produits = new ConcurrentHashMap<>();

    private final AtomicLong sequence = new AtomicLong(0);

    public ProduitDAO() {

        save(new Produit(null, "Laptop", "Dell XPS 13", new BigDecimal("9500.00"), 5));

        save(new Produit(null, "Souris", "Logitech MX Master", new BigDecimal("650.00"), 20));

    }

    public void save(Produit produit) {

        if(produit.getId() != null) {

            produits.put(produit.getId(), produit);

            return;

        }

        Long idGen = sequence.incrementAndGet();

        produit.setId(idGen);

        produits.put(idGen, produit);

    }

    public List<Produit> findAll() {

        List<Produit> listeProduits = new ArrayList<>(produits.values());

        listeProduits.sort(Comparator.comparing(Produit::getId));

        return listeProduits;

    }

    public Produit findById(Long id) {

        Produit p = produits.get(id);

        if(p != null) {

            return p;}

        return null;

    }

    public void delete(Long id) {

        produits.remove(id);

    }

}