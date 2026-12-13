import { Component, ElementRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { marked } from 'marked';
import DOMPurify from 'dompurify';
import { ChatService } from '../services/chat.service';

type ChatMode = 'agent' | 'rag';

interface ChatMessage {
  type: 'user' | 'bot';
  text: string;
  html?: SafeHtml;
  loading?: boolean;
  seconds?: number;
}

@Component({
  selector: 'app-chat',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './chat.component.html',
  styleUrl: './chat.component.css'
})
export class ChatComponent {
  @ViewChild('messagesContainer') messagesContainer?: ElementRef<HTMLDivElement>;

  mode: ChatMode = 'agent';
  input = '';
  busy = false;

  /** Identifiant de conversation envoyé au backend (mémoire par utilisateur). */
  private conversationId = this.newConversationId();

  private readonly greetings: Record<ChatMode, string> = {
    agent: 'Bonjour ! Je suis l’agent catalogue. Je peux lister les produits, donner un prix, calculer des statistiques ou créer un produit.',
    rag: 'Bonjour ! Je réponds aux questions sur la garantie, la livraison, les retours et les conditions générales de vente.'
  };

  private readonly histories: Record<ChatMode, ChatMessage[]> = {
    agent: [{ type: 'bot', text: this.greetings.agent }],
    rag: [{ type: 'bot', text: this.greetings.rag }]
  };

  constructor(private sanitizer: DomSanitizer, private chatService: ChatService) {}

  get messages(): ChatMessage[] {
    return this.histories[this.mode];
  }

  get suggestions(): string[] {
    return this.mode === 'agent'
      ? [
          'Quels sont vos produits ?',
          'Avez-vous des écrans ?',
          'Quel est le prix moyen de vos articles ?',
          'Quelle est la capitale du Brésil ?'
        ]
      : [
          'Quels sont les frais de livraison pour Sfax ?',
          'Quel est le délai de retour ?',
          'Puis-je payer en 3 fois ?',
          'Que faites-vous de mes données personnelles ?'
        ];
  }

  get loadingLabel(): string {
    return this.mode === 'agent' ? "L'agent réfléchit" : 'Le RAG recherche';
  }

  setMode(mode: ChatMode): void {
    if (this.busy || this.mode === mode) return;
    this.mode = mode;
    this.scrollToBottom();
  }

  clear(): void {
    if (this.busy) return;
    this.histories[this.mode] = [{ type: 'bot', text: this.greetings[this.mode] }];
    this.conversationId = this.newConversationId();
    this.scrollToBottom();
  }

  ask(question?: string): void {
    question = (question ?? this.input).trim();
    if (!question || this.busy) return;

    this.input = '';
    const history = this.messages;
    history.push({ type: 'user', text: question });

    const bubble: ChatMessage = { type: 'bot', text: '', loading: true, seconds: 0 };
    history.push(bubble);
    this.busy = true;
    this.scrollToBottom();

    const timer = setInterval(() => {
      bubble.seconds = (bubble.seconds ?? 0) + 1;
    }, 1000);

    const request = this.mode === 'agent'
      ? this.chatService.ask(question, this.conversationId)
      : this.chatService.askRag(question);

    request.subscribe({
      next: (md: string) => {
        const html = DOMPurify.sanitize(marked.parse(md) as string);
        bubble.html = this.sanitizer.bypassSecurityTrustHtml(html);
        bubble.text = '';
      },
      error: (err) => {
        bubble.text = this.errorMessage(err);
        clearInterval(timer);
        bubble.loading = false;
        this.busy = false;
        this.scrollToBottom();
      },
      complete: () => {
        clearInterval(timer);
        bubble.loading = false;
        this.busy = false;
        this.scrollToBottom();
      }
    });
  }

  private newConversationId(): string {
    if (typeof crypto !== 'undefined' && typeof crypto.randomUUID === 'function') {
      return crypto.randomUUID();
    }
    return 'conv-' + Date.now() + '-' + Math.random().toString(36).slice(2);
  }

  private errorMessage(err: any): string {
    let msg = "Impossible de joindre l'assistant.";
    if (err?.status) {
      msg = 'Erreur HTTP ' + err.status;
      try {
        const body = typeof err.error === 'string' ? JSON.parse(err.error) : err.error;
        if (body?.message) {
          msg += ' : ' + body.message;
        } else if (typeof err.error === 'string' && err.error.trim()) {
          msg += ' : ' + err.error;
        }
      } catch {
        if (typeof err.error === 'string' && err.error.trim()) {
          msg += ' : ' + err.error;
        }
      }
    }
    return msg;
  }

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = this.messagesContainer?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    });
  }
}
