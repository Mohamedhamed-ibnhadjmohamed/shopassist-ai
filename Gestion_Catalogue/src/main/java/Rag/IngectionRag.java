
package Rag;

import lombok.AllArgsConstructor;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import jakarta.annotation.PostConstruct;

import java.util.ArrayList;
import java.util.List;

@Service
@AllArgsConstructor
public class IngectionRag {

    private final VectorStore vectorStore;

    @PostConstruct
    public void documentIngectionRag() {

        // 1. Charger les documents TXT et PDF
        List<Document> liste = new ArrayList<>();

        liste.addAll(new TextReader("classpath:docs/garantie.txt").read());
        liste.addAll(new TextReader("classpath:docs/livraison.txt").read());
        liste.addAll(new TextReader("classpath:docs/retour.txt").read());

        liste.addAll(
                new PagePdfDocumentReader("classpath:docs/cgv.pdf").read()
        );

        // 2. Diviser les documents en petits chunks
        TokenTextSplitter token = TokenTextSplitter.builder()
                .withChunkSize(200)
                .build();

        List<Document> chunks = token.apply(liste);


        System.out.println("Nombre de documents : " + liste.size());
        System.out.println("Nombre de chunks : " + chunks.size());


        vectorStore.add(chunks);

        System.out.println("Injection RAG terminée avec succès !");
    }
}
