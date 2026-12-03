package com.polytechnique.ts.gestion_catalogue.rag;

import jakarta.annotation.PostConstruct;
import lombok.AllArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Pipeline d'ingestion RAG : Lire -> Découper -> Vectoriser.
 * Exécuté une seule fois au démarrage de l'application.
 */
@Service
@AllArgsConstructor
public class RagIngestionService {

    private final VectorStore vectorStore;

    @PostConstruct
    public void ingestDocuments() {
        System.out.println("=== Debut de l'ingestion ===");

        // 1. Lire les documents (un lecteur par format)
        List<Document> documents = new ArrayList<>();
        documents.addAll(new TextReader("classpath:docs/garantie.txt").read());
        documents.addAll(new TextReader("classpath:docs/livraison.txt").read());
        documents.addAll(new TextReader("classpath:docs/retour.txt").read());
        documents.addAll(new PagePdfDocumentReader("classpath:docs/cgv.pdf").read());

        // 2. Découper en chunks d'environ 200 tokens
        TokenTextSplitter splitter = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();
        List<Document> chunks = splitter.apply(documents);

        // 3. Vectoriser et stocker
        System.out.println("Documents lus : " + documents.size());
        System.out.println("Chunks generes : " + chunks.size());
        vectorStore.add(chunks);
        System.out.println("=== Ingestion terminee ===");
    }
}
