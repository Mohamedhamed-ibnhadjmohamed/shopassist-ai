package com.polytechnique.ts.gestion_catalogue.services;

import com.polytechnique.ts.gestion_catalogue.entites.Categorie;
import com.polytechnique.ts.gestion_catalogue.entites.Produit;
import com.polytechnique.ts.gestion_catalogue.repositories.ProduitRepository;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class ServiceProduit implements IServiceProduit{
    //@Autowired
    private ProduitRepository produitRepository;

    /*public ServiceProduit(ProduitRepository produitRepository){
        this.produitRepository= produitRepository;
    }
    */

    @Override
    public void ajouterProduit(Produit p) {
        produitRepository.save(p);
    }

    @Override
    public void supprimerProduit(long id) {
        produitRepository.deleteById(id);

    }

    @Override
    public void modifierProduit(long id, Produit p) {
        Produit pp=produitRepository.findById(id).orElse(null);
        if (pp!=null){
            pp.setNom(p.getNom());
            pp.setQte(p.getQte());
            pp.setPrix(p.getPrix());
            pp.setCategorie(p.getCategorie());
            produitRepository.save(pp);
        }

    }

    @Override
    public Produit getProduit(long id) {
        return produitRepository.findById(id).orElseThrow(()-> new RuntimeException("id"+id+" du produit n'existe pas"));
    }

    @Override
    public List<Produit> getAllProduit() {
        return produitRepository.findAll();
    }

    @Override
    public List<Produit> getProduitsParMC(String mc) {
        return produitRepository.findByNomContaining(mc);
    }
}
