
package com.polytechnique.ts.gestion_catalogue.services;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;

import java.util.List;

public interface IServiceCategorie {
    Categorie ajouterCategorie(Categorie categorie);
    Categorie modifierCategorie(Categorie categorie);
    void supprimerCategorie(Long id);
    Categorie getCategorie(Long id);
    List<Categorie> getAllCategories();
}
