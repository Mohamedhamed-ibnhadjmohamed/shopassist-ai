package com.polytechnique.ts.gestion_catalogue;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import com.polytechnique.ts.gestion_catalogue.entites.Produit;
import com.polytechnique.ts.gestion_catalogue.repositories.CategorieRepository;
import com.polytechnique.ts.gestion_catalogue.repositories.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class GestionCatalogueApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestionCatalogueApplication.class, args);
    }

    /**
     * Jeu de données de démonstration, inséré uniquement si la base est vide.
     * Permet de tester l'agent MCP (prix des produits) sans script SQL externe.
     */
    @Bean
    CommandLineRunner initData(CategorieRepository categorieRepository,
                               ProduitRepository produitRepository) {
        return args -> {
            if (categorieRepository.count() > 0 || produitRepository.count() > 0) {
                return;
            }

            Categorie informatique = Categorie.builder().nom("Informatique").build();
            Categorie audio = Categorie.builder().nom("Audio").build();
            Categorie accessoires = Categorie.builder().nom("Accessoires").build();

            categorieRepository.saveAll(List.of(informatique, audio, accessoires));

            produitRepository.saveAll(List.of(
                    Produit.builder().nom("Clavier Mécanique Logitech").prix(280).qte(10).categorie(informatique).build(),
                    Produit.builder().nom("Souris Sans Fil").prix(45).qte(20).categorie(informatique).build(),
                    Produit.builder().nom("Ecran 27 pouces 4K").prix(850).qte(5).categorie(informatique).build(),
                    Produit.builder().nom("Casque Audio").prix(120).qte(15).categorie(audio).build(),
                    Produit.builder().nom("Câble USB-C").prix(25).qte(50).categorie(accessoires).build()
            ));
        };
    }
}
