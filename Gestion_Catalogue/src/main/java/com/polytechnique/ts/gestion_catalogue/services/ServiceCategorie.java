
package com.polytechnique.ts.gestion_catalogue.services;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import com.polytechnique.ts.gestion_catalogue.repositories.CategorieRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
public class ServiceCategorie implements IServiceCategorie {

    private CategorieRepository categorieRepository;

    @Override
    public Categorie ajouterCategorie(Categorie categorie) {
        return categorieRepository.save(categorie);
    }
    @Override
    public Categorie modifierCategorie(Categorie categorie) {
        return categorieRepository.save(categorie);
    }
    @Override
    @Transactional
    public void supprimerCategorie(Long id) {
        // La relation Categorie -> Produit est en cascade : supprimer la categorie
        // supprime aussi ses produits (comportement annonce dans l'interface).
        if (categorieRepository.existsById(id)) {
            categorieRepository.deleteById(id);
        }
    }
    @Override
    public Categorie getCategorie(Long id) {
        return categorieRepository.findById(id).orElse(null);
    }
    @Override
    public List<Categorie> getAllCategories() {
        return categorieRepository.findAll();
    }
}
