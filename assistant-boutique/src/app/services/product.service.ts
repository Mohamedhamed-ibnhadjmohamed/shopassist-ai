import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Produit } from '../models/produit';

@Injectable({ providedIn: 'root' })
export class ProductService {
  private readonly baseUrl = '/product';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Produit[]> {
    return this.http.get<Produit[]>(`${this.baseUrl}/all`);
  }

  getById(id: number): Observable<Produit> {
    return this.http.get<Produit>(`${this.baseUrl}/${id}`);
  }

  search(mc: string): Observable<Produit[]> {
    const params = new HttpParams().set('mc', mc);
    return this.http.get<Produit[]>(`${this.baseUrl}/search`, { params });
  }

  create(produit: Produit): Observable<void> {
    return this.http.post<void>(this.baseUrl, produit);
  }

  update(id: number, produit: Produit): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/update/${id}`, produit);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}