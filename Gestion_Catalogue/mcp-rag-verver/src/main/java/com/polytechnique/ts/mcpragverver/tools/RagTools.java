package com.polytechnique.ts.mcpragverver.tools;

import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


@Component
public class RagTools {

    private final VectorStore vectorStore;

    /** Nombre de chunks retournes par la recherche vectorielle. */
    private final int topK;

    /** Score minimal de similarite pour retenir un chunk. */
    private final double similarityThreshold;

    public RagTools(VectorStore vectorStore,
                    @Value("${rag.top-k:10}") int topK,
                    @Value("${rag.similarity-threshold:0.5}") double similarityThreshold) {
        this.vectorStore = vectorStore;
        this.topK = topK;
        this.similarityThreshold = similarityThreshold;
    }

    @McpTool(name = "searchKnowledgeBase", description = """
            Recherche dans les documents de la boutique (CGV, retours, livraison, garantie, paiement).
            Ne contient PAS les prix ni les stocks.
            """)
    public String searchKnowledgeBase(@McpToolParam(description = "Question de l'utilisateur") String query) {

        List<Document> docs = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .similarityThreshold(similarityThreshold)
                        .topK(topK)
                        .build()
        );

        return docs.stream().map(Document::getText).collect(Collectors.joining("\n"));
    }

}
