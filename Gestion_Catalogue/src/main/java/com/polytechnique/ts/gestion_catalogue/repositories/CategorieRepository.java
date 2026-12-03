package com.polytechnique.ts.gestion_catalogue.repositories;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    //derif query
    //ajouter produit
    //service
    //controlleur
    //test swaqer

}