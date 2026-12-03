package com.polytechnique.ts.mcpserver.tools;

import com.polytechnique.ts.mcpserver.entites.Produit;
import com.polytechnique.ts.mcpserver.repositories.ProduitRepository;
import lombok.AllArgsConstructor;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@AllArgsConstructor
public class ProductTools {
    private ProduitRepository produitRepository;

    @McpTool (name="getProducts",description = "returne la liste de tous les produits dans ma base de donnée ")
    public List<Produit> getAllProduct(){
        return produitRepository.findAll();
    }

    @McpTool(name="getProduct",description = "returne le produit appartire de son id ")
    public Produit getProduit(@McpToolParam(description = "l 'id de produit ") long id) {
        return produitRepository.findById(id).orElseThrow(()-> new RuntimeException("id"+id+" du produit n'existe pas"));
    }

    @McpTool(
            name = "getCatalogueStatistics",
            description = "Fournit des statistiques clés sur le catalogue : total, prix moyen, produit le plus cher et le moins cher"
    )
    public Map<String, Object> getCatalogueStatistics() {

        List<Produit> produits = produitRepository.findAll();
        long total = produits.size();

        double moyenne = produits.stream()
                .mapToDouble(Produit::getPrix)
                .average()
                .orElse(0.0);

        Produit max = produits.stream()
                .max(Comparator.comparingDouble(Produit::getPrix))
                .orElse(null);

        Produit min = produits.stream()
                .min(Comparator.comparingDouble(Produit::getPrix))
                .orElse(null);

        // 3. Construire la Map
        Map<String, Object> statistiques = new HashMap<>();

        statistiques.put("total", total);
        statistiques.put("min", min);
        statistiques.put("max", max);
        statistiques.put("moyenne", moyenne);

        return statistiques;
    }

    @McpTool(name = "createProduct", description = "Cree et enregistre un nouveau produit dans la base de donnees MySQL")
    public Produit createProduct(
            @McpToolParam(description = "Nom commercial du produit", required = true) String nom,
            @McpToolParam(description = "Prix de vente en dinars (positif)", required = true) double prix,
            @McpToolParam(description = "Quantite initiale en stock", required = true) int quantite) {

        // 1. Validation defensive (prix > 0, quantite >= 0)
        if (prix <= 0) {
            throw new IllegalArgumentException("Le prix doit etre strictement positif");
        }
        if (quantite < 0) {
            throw new IllegalArgumentException("La quantite ne peut pas etre negative");
        }

        // 2. Instancier l'entite Produit
        Produit produit = new Produit();
        produit.setNom(nom);
        produit.setPrix(prix);
        produit.setQte(quantite);

        // 3. Enregistrer via produitRepository.save(...) et retourner l'entite
        return produitRepository.save(produit);
    }

}