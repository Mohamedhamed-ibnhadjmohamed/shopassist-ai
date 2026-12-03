export interface Produit {
  id?: number;
  nom: string;
  prix: number;
  qte: number;
  categorie?: Categorie;
}

export interface Categorie {
  id?: number;
  nom: string;
}