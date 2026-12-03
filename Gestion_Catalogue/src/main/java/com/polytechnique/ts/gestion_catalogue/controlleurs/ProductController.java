
package com.polytechnique.ts.gestion_catalogue.controlleurs;

import com.polytechnique.ts.gestion_catalogue.entites.Produit;
import com.polytechnique.ts.gestion_catalogue.services.IServiceProduit;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/product")
@CrossOrigin("*")
public class ProductController {

    private final IServiceProduit serviceProduit;

    // Afficher tous les produits
    @GetMapping("/all")
    public List<Produit> getAll() {
        return serviceProduit.getAllProduit();
    }

    // Rechercher un produit par son ID
    @GetMapping("/{id}")
    public Produit getById(@PathVariable long id) {
        return serviceProduit.getProduit(id);
    }

    // Rechercher les produits par mot-clé
    @GetMapping("/search")
    public List<Produit> getProduitBKW(
            @RequestParam("mc") String mc) {
        return serviceProduit.getProduitsParMC(mc);
    }

    // Supprimer un produit
    @DeleteMapping("/{id}")
    public void deleteProduit(@PathVariable long id) {
        serviceProduit.supprimerProduit(id);
    }

    // Ajouter un produit
    @PostMapping
    public void create(@RequestBody Produit p) {
        serviceProduit.ajouterProduit(p);
    }

    // Modifier un produit
    @PutMapping("/update/{id}")
    public void updateProduit(
            @PathVariable long id,
            @RequestBody Produit p) {
        serviceProduit.modifierProduit(id, p);
    }
}
