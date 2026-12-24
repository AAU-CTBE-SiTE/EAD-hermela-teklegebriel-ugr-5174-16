package com.craft.springai.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final ChatModel chatModel;

    // Constructor injection: Spring gives us the ChatClient.Builder and the ChatModel
    // (both created by auto-configuration). No @Autowired needed with a single constructor.
    public ChatService(ChatClient.Builder builder, ChatModel chatModel) {
        this.chatModel = chatModel;
        this.chatClient = builder
                .defaultSystem("You are a helpful assistant for university students. Keep answers short and clear.")
                .build();
    }

    // High-level fluent API: ChatClient
    public String ask(String message) {
        return chatClient.prompt()
                .user(message)
                .call()
                .content();
    }

    // Low-level API: call the ChatModel (OllamaChatModel) directly, no system prompt, no fluent API
    public String askRaw(String message) {
        return chatModel.call(message);
    }
}
