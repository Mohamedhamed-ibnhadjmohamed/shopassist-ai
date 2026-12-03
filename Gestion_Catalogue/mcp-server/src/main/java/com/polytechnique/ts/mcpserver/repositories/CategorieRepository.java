package com.polytechnique.ts.mcpserver.repositories;

import com.polytechnique.ts.mcpserver.entites.Categorie;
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