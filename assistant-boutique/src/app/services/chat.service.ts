import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ChatService {
  constructor(private http: HttpClient) {}

  /** Agent catalogue : outils MCP + mémoire de conversation. */
  ask(message: string, conversationId: string): Observable<string> {
    const params = new HttpParams()
      .set('request', message)
      .set('conversationId', conversationId);
    return this.http.get('/chat', { params, responseType: 'text' });
  }

  /** RAG documentaire : garantie, livraison, retour, CGV. */
  askRag(question: string): Observable<string> {
    const params = new HttpParams().set('question', question);
    return this.http.get('/naive-rag', { params, responseType: 'text' });
  }
}
