
package com.polytechnique.ts.gestion_catalogue.controlleurs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final ChatClient chatClient;

    public RagController(
            VectorStore vectorStore,
            ChatClient.Builder chatClientBuilder) {

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es l’assistant du service client de la boutique Polytechnique Sousse.

                        Règles :
                        1. Réponds uniquement à la question posée par l’utilisateur.
                        2. Utilise UNIQUEMENT les informations du contexte fourni.
                        3. Le contexte contient des articles et des FAQ. Ne réponds jamais à une question qui figure dans le contexte : ignore ces questions et réponds à celle de l’utilisateur.
                        4. Distingue clairement les délais (heures/jours) des frais (DT).
                        5. Si l’information n’est pas dans le contexte, réponds exactement :
                           "Je ne dispose pas de cette information dans nos documents."
                        6. Cite l’article ou la section utilisée quand c’est possible. Sois concis.
                        """)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(
                                        SearchRequest.builder()
                                                .similarityThreshold(0.5)
                                                .topK(5)
                                                .build()
                                )
                                .build(),
                        new SimpleLoggerAdvisor(1)
                )
                .build();
    }

    @GetMapping({"/naive-rag", "/rag-naif"})
    public String ragNaif(@RequestParam String question) {

        return chatClient
                .prompt()
                .user(question)
                .call()
                .content();
    }
}
