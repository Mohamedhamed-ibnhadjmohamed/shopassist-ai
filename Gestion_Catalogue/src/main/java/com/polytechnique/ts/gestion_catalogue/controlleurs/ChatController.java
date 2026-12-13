package com.polytechnique.ts.gestion_catalogue.controlleurs;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private ChatClient chatClient;
    public ChatController(ChatClient.Builder chatClient, ChatMemory chatMemory, SyncMcpToolCallbackProvider productTools){

        this.chatClient= chatClient
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(productTools)
                .defaultSystem("""
                                Tu es l’ assistant du service client de la boutique Polytechnique Sousse .
                                Tu disposes de deux familles d’outils distants :
                                1. Les outils PRODUITS ( getProducts , getProduct , getCatalogueStatistics , createProduct ) : prix , stock et categorie des produits du catalogue .
                                2. L’outil DOCUMENTS ( searchKnowledgeBase ) : regles de la boutique ( retours , remboursements , livraison , garantie , moyens de
                                paiement ).
                                Regles :
                                - Si la question necessite plusieurs informations , appelle plusieurs outils avant de repondre .
                                - Pour une salutation ou une question de politesse , reponds directement sans outil .
                                - Si aucun outil ne fournit l’information , reponds : "Je ne sais pas "
                                - Ne donne jamais d’ informations inventees .
                            """)
                .build();
    }

    @GetMapping("/chat")
    public String chat(@RequestParam String request,
                       @RequestParam(required = false, defaultValue = "default") String conversationId){
        String id = conversationId.isBlank() ? "default" : conversationId.trim();
        return chatClient.prompt()
                .user(request)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, id))
                .call()
                .content();
    }


}
