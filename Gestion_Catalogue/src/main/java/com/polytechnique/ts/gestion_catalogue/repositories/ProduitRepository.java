package com.polytechnique.ts.gestion_catalogue.repositories;

import com.polytechnique.ts.gestion_catalogue.entites.Produit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
@Repository
public interface ProduitRepository extends JpaRepository<Produit, Long> {
    //derif query
    List<Produit> findByNomContaining(String mc);

    @Query("SELECT p from Produit p WHERE p.nom LIKE %:x%")
    List<Produit> rechercherParMotCle(@Param("x") String mc);
}