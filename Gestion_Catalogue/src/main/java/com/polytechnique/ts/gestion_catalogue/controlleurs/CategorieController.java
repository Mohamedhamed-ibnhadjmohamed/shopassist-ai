
package com.polytechnique.ts.gestion_catalogue.controlleurs;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import com.polytechnique.ts.gestion_catalogue.services.IServiceCategorie;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@AllArgsConstructor
@RequestMapping("/categorie")
@CrossOrigin("*")
public class CategorieController {

    private IServiceCategorie serviceCategorie;

    @PostMapping("/add")
    public Categorie ajouterCategorie(@RequestBody Categorie categorie) {
        return serviceCategorie.ajouterCategorie(categorie);
    }

    @PutMapping("/update")
    public Categorie modifierCategorie(@RequestBody Categorie categorie) {
        return serviceCategorie.modifierCategorie(categorie);
    }

    @DeleteMapping("/delete/{id}")
    public void supprimerCategorie(@PathVariable Long id) {
        serviceCategorie.supprimerCategorie(id);
    }

    // Récupérer une catégorie par ID
    @GetMapping("/get/{id}")
    public Categorie getCategorie(@PathVariable Long id) {
        return serviceCategorie.getCategorie(id);
    }
    @GetMapping("/all")
    public List<Categorie> getAllCategories() {
        return serviceCategorie.getAllCategories();
    }
}
