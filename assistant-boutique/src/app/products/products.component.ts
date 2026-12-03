import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../services/product.service';
import { CategorieService } from '../services/categorie.service';
import { Categorie, Produit } from '../models/produit';

interface ProduitForm {
  nom: string;
  prix: number;
  qte: number;
  categorieId: number | null;
}

@Component({
  selector: 'app-products',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './products.component.html',
  styleUrl: './products.component.css'
})
export class ProductsComponent implements OnInit {
  produits: Produit[] = [];
  categories: Categorie[] = [];
  search = '';
  loading = false;
  saving = false;
  error = '';
  success = '';
  showForm = false;
  editingId: number | null = null;
  form: ProduitForm = this.emptyForm();

  constructor(
    private productService: ProductService,
    private categorieService: CategorieService
  ) {}

  ngOnInit(): void {
    this.loadCategories();
    this.loadProducts();
  }

  loadProducts(): void {
    this.loading = true;
    this.error = '';
    const keyword = this.search.trim();
    const request = keyword
      ? this.productService.search(keyword)
      : this.productService.getAll();

    request.subscribe({
      next: (data) => {
        this.produits = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = this.message(err);
        this.loading = false;
      }
    });
  }

  loadCategories(): void {
    this.categorieService.getAll().subscribe({
      next: (data) => { this.categories = data; },
      error: (err) => { this.error = this.message(err); }
    });
  }

  openCreate(): void {
    this.editingId = null;
    this.form = this.emptyForm();
    this.showForm = true;
    this.error = '';
    this.success = '';
  }

  openEdit(produit: Produit): void {
    this.editingId = produit.id ?? null;
    this.form = {
      nom: produit.nom,
      prix: produit.prix,
      qte: produit.qte,
      categorieId: produit.categorie?.id ?? null
    };
    this.showForm = true;
    this.error = '';
    this.success = '';
  }

  cancel(): void {
    this.showForm = false;
    this.editingId = null;
  }

  save(): void {
    const nom = this.form.nom.trim();
    if (!nom) {
      this.error = 'Le nom du produit est obligatoire.';
      return;
    }
    if (Number(this.form.prix) < 0 || Number(this.form.qte) < 0) {
      this.error = 'Le prix et la quantité doivent être positifs.';
      return;
    }

    const categorie = this.form.categorieId != null
      ? this.categories.find(c => c.id === this.form.categorieId)
      : undefined;

    const payload: Produit = {
      nom,
      prix: Number(this.form.prix),
      qte: Number(this.form.qte),
      categorie
    };

    this.saving = true;
    this.error = '';
    this.success = '';

    const request = this.editingId != null
      ? this.productService.update(this.editingId, payload)
      : this.productService.create(payload);

    request.subscribe({
      next: () => {
        this.saving = false;
        this.showForm = false;
        this.success = this.editingId != null ? 'Produit modifié.' : 'Produit ajouté.';
        this.loadProducts();
      },
      error: (err) => {
        this.saving = false;
        this.error = this.message(err);
      }
    });
  }

  remove(produit: Produit): void {
    if (produit.id == null) return;
    if (!confirm(`Supprimer le produit « ${produit.nom} » ?`)) return;

    this.error = '';
    this.success = '';
    this.productService.delete(produit.id).subscribe({
      next: () => {
        this.success = 'Produit supprimé.';
        this.loadProducts();
      },
      error: (err) => { this.error = this.message(err); }
    });
  }

  trackById(_: number, item: Produit): number | undefined {
    return item.id;
  }

  private emptyForm(): ProduitForm {
    return { nom: '', prix: 0, qte: 0, categorieId: null };
  }

  private message(err: any): string {
    if (err?.status) {
      let msg = 'Erreur HTTP ' + err.status;
      if (typeof err.error === 'string' && err.error.trim()) {
        msg += ' : ' + err.error;
      }
      return msg;
    }
    return 'Impossible de contacter le backend.';
  }
}
