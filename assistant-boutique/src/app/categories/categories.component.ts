import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CategorieService } from '../services/categorie.service';
import { Categorie } from '../models/produit';

@Component({
  selector: 'app-categories',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './categories.component.html',
  styleUrl: './categories.component.css'
})
export class CategoriesComponent implements OnInit {
  categories: Categorie[] = [];
  loading = false;
  saving = false;
  error = '';
  success = '';
  showForm = false;
  editingId: number | null = null;
  nom = '';

  constructor(private categorieService: CategorieService) {}

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.categorieService.getAll().subscribe({
      next: (data) => {
        this.categories = data;
        this.loading = false;
      },
      error: (err) => {
        this.error = this.message(err);
        this.loading = false;
      }
    });
  }

  openCreate(): void {
    this.editingId = null;
    this.nom = '';
    this.showForm = true;
    this.error = '';
    this.success = '';
  }

  openEdit(categorie: Categorie): void {
    this.editingId = categorie.id ?? null;
    this.nom = categorie.nom;
    this.showForm = true;
    this.error = '';
    this.success = '';
  }

  cancel(): void {
    this.showForm = false;
    this.editingId = null;
  }

  save(): void {
    const nom = this.nom.trim();
    if (!nom) {
      this.error = 'Le nom de la catégorie est obligatoire.';
      return;
    }

    this.saving = true;
    this.error = '';
    this.success = '';

    const request = this.editingId != null
      ? this.categorieService.update({ id: this.editingId, nom })
      : this.categorieService.add({ nom });

    request.subscribe({
      next: () => {
        this.saving = false;
        this.showForm = false;
        this.success = this.editingId != null ? 'Catégorie modifiée.' : 'Catégorie ajoutée.';
        this.load();
      },
      error: (err) => {
        this.saving = false;
        this.error = this.message(err);
      }
    });
  }

  remove(categorie: Categorie): void {
    if (categorie.id == null) return;
    const warning = `Supprimer la catégorie « ${categorie.nom} » ?\n\n`
      + 'Attention : le backend est configuré en cascade ; les produits liés peuvent être supprimés.';
    if (!confirm(warning)) return;

    this.error = '';
    this.success = '';
    this.categorieService.delete(categorie.id).subscribe({
      next: () => {
        this.success = 'Catégorie supprimée.';
        this.load();
      },
      error: (err) => { this.error = this.message(err); }
    });
  }

  trackById(_: number, item: Categorie): number | undefined {
    return item.id;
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
