package com.polytechnique.ts.gestion_catalogue.services;

import com.polytechnique.ts.gestion_catalogue.entites.Produit;

import java.util.List;

public interface IServiceProduit {
    void ajouterProduit(Produit p);
    void supprimerProduit(long id );
    void modifierProduit(long id , Produit p);
    Produit getProduit(long id);
    List<Produit> getAllProduit();
    List<Produit> getProduitsParMC(String mc);

}
