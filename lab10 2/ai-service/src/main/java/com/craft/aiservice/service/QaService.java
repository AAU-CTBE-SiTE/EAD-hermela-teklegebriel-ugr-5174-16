package com.craft.aiservice.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class QaService {

    private final ChatClient chatClient;
    private final DataService dataService;

    public QaService(ChatClient.Builder builder, DataService dataService) {
        this.dataService = dataService;
        this.chatClient = builder
                .defaultSystem("""
                        You answer questions about customers and their orders.
                        Use ONLY the DATA given in the message. Do not invent anything.
                        Give a short, direct answer, for example:
                        'Customer 101 placed 4 orders: Laptop, Mouse, Keyboard, Monitor.'
                        If the answer is not in the DATA, say you do not know.
                        """)
                .build();
    }

    public String ask(String question) {
        String facts = dataService.buildFacts();
        try {
            return chatClient.prompt()
                    .user(u -> u.text("DATA:\n{facts}\n\nQUESTION: {question}")
                            .param("facts", facts)
                            .param("question", question))
                    .call()
                    .content();
        } catch (Exception e) {
            // Ollama not running / model not pulled: still show the facts so you can demo
            return "Ollama is not reachable (" + e.getClass().getSimpleName() + "). "
                    + "Start Ollama and run: ollama pull llama3.2\n\nHere is the data instead:\n" + facts;
        }
    }
}
