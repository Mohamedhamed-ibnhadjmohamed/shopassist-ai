import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Categorie } from '../models/produit';

@Injectable({ providedIn: 'root' })
export class CategorieService {
  private readonly baseUrl = '/categorie';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Categorie[]> {
    return this.http.get<Categorie[]>(`${this.baseUrl}/all`);
  }

  get(id: number): Observable<Categorie> {
    return this.http.get<Categorie>(`${this.baseUrl}/get/${id}`);
  }

  add(categorie: Categorie): Observable<Categorie> {
    return this.http.post<Categorie>(`${this.baseUrl}/add`, categorie);
  }

  update(categorie: Categorie): Observable<Categorie> {
    return this.http.put<Categorie>(`${this.baseUrl}/update`, categorie);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/delete/${id}`);
  }
}