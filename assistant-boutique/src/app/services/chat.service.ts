import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private readonly baseUrl = '/chat';

  constructor(private http: HttpClient) {}

  ask(message: string): Observable<string> {
    const params = new HttpParams().set('request', message);
    return this.http.get(this.baseUrl, { params, responseType: 'text' });
  }
}