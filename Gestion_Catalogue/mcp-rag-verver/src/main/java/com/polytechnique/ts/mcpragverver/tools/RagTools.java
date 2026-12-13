package com.polytechnique.ts.mcpragverver.tools;

import lombok.AllArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;


@Component
@AllArgsConstructor
public class RagTools {

    private VectorStore vectorStore;

    @McpTool(name = "searchKnowledgeBase", description = """
             Recherche dans les documents de la boutique (CGV ,
            
            retours , livraison , garantie , paiement ). Ne contient PAS les prix ni les
            
            stocks .
            """
    )
    public String searchKnowledgeBase(@McpToolParam(description = "requet de l'utelisateur") String query) {

        List<Document> docs =vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(query)
                        .similarityThreshold(0.5)
                        .topK(5)
                        .build()
        );

        return docs.stream().map( d->d.getText()).collect(Collectors.joining( " \n"));
    }

}

