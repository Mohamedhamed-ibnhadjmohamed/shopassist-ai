import { Component, ViewChild, ElementRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { marked } from 'marked';
import DOMPurify from 'dompurify';
import { ChatService } from './services/chat.service';

interface ChatMessage {
  type: 'user' | 'bot';
  text: string;
  html?: SafeHtml;
  loading?: boolean;
  seconds?: number;
}

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent {
  @ViewChild('messagesContainer') messagesContainer?: ElementRef<HTMLDivElement>;

  messages: ChatMessage[] = [
    { type: 'bot', text: 'Bonjour ! Posez-moi vos questions sur le catalogue.' }
  ];
  input = '';
  busy = false;

  constructor(private sanitizer: DomSanitizer, private chatService: ChatService) {}

  ask(question?: string): void {
    question = (question ?? this.input).trim();
    if (!question || this.busy) return;

    this.input = '';
    this.messages.push({ type: 'user', text: question });

    const bubble: ChatMessage = { type: 'bot', text: '', loading: true, seconds: 0 };
    this.messages.push(bubble);
    this.busy = true;
    this.scrollToBottom();

    const timer = setInterval(() => {
      bubble.seconds = (bubble.seconds ?? 0) + 1;
    }, 1000);

    this.chatService.ask(question).subscribe({
      next: (md: string) => {
        const html = DOMPurify.sanitize(marked.parse(md) as string);
        bubble.html = this.sanitizer.bypassSecurityTrustHtml(html);
        bubble.text = '';
      },
      error: (err) => {
        let msg = "Impossible de joindre l'agent.";
        if (err?.status) {
          msg = 'Erreur HTTP ' + err.status;
          try {
            const body = typeof err.error === 'string' ? JSON.parse(err.error) : err.error;
            if (body?.message) msg += ' : ' + body.message;
          } catch { /* ignore */ }
        }
        bubble.text = msg;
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

  private scrollToBottom(): void {
    setTimeout(() => {
      const el = this.messagesContainer?.nativeElement;
      if (el) el.scrollTop = el.scrollHeight;
    });
  }
}