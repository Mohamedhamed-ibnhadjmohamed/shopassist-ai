
package com.polytechnique.ts.gestion_catalogue.controlleurs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RagController {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public RagController(
            VectorStore vectorStore,
            ChatClient.Builder chatClientBuilder) {

        this.vectorStore = vectorStore;

        this.chatClient = chatClientBuilder
                .defaultSystem("""
                        Tu es l’assistant du service client
                        de la boutique Polytechnique Sousse.

                        Tu réponds UNIQUEMENT en te basant
                        sur le contexte fourni.

                        Si l’information n’est pas dans le contexte,
                        réponds :
                        "Je ne dispose pas de cette information
                        dans nos documents."
                        """)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore)
                                .searchRequest(
                                        SearchRequest.builder()
                                                .similarityThreshold(0.5)
                                                .topK(5)
                                                .build()
                                )
                                .build()
                )
                .build();
    }

    @GetMapping("/rag-naif")
    public String ragNaif(@RequestParam String question) {

        return chatClient
                .prompt()
                .user(question)
                .call()
                .content();
    }
}
