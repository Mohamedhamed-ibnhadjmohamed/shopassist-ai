
package com.polytechnique.ts.gestion_catalogue;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import com.polytechnique.ts.gestion_catalogue.entites.Produit;
import com.polytechnique.ts.gestion_catalogue.repositories.CategorieRepository;
import com.polytechnique.ts.gestion_catalogue.repositories.ProduitRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.polytechnique.ts.gestion_catalogue", "config", "Rag"})
public class GestionCatalogueApplication {

   // @Bean
    CommandLineRunner commandLineRunner(
            CategorieRepository categorieRepository,
            ProduitRepository produitRepository) {

        return args -> {

            // Création des catégories
            Categorie c1 = new Categorie(null, "informatique", null);

            Categorie c2 = Categorie.builder()
                    .nom("electronique")
                    .build();

            // Sauvegarde des catégories
            categorieRepository.save(c1);
            categorieRepository.save(c2);

            // Création et sauvegarde du premier produit
            produitRepository.save(
                    Produit.builder()
                            .nom("pc")
                            .qte(10)
                            .prix(5000)
                            .categorie(c1)
                            .build()
            );

            // Création et sauvegarde du deuxième produit
            produitRepository.save(
                    Produit.builder()
                            .nom("clavier")
                            .qte(10)
                            .prix(5000)
                            .categorie(c2)
                            .build()
            );
        };
    }

    public static void main(String[] args) {
        SpringApplication.run(
                GestionCatalogueApplication.class,
                args
        );
    }
}
