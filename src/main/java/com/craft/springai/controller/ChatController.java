package com.craft.springai.controller;

import com.craft.springai.dto.ChatRequest;
import com.craft.springai.service.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.function.Supplier;

@RestController
@RequestMapping("/ai")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    // GET /ai/chat?message=What is Spring Boot?
    @GetMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> chat(@RequestParam String message) {
        return reply(() -> chatService.ask(message));
    }

    // POST /ai/chat   body: {"message": "Explain dependency injection"}
    @PostMapping(value = "/chat", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> chatPost(@RequestBody ChatRequest request) {
        return reply(() -> chatService.ask(request.message()));
    }

    // GET /ai/raw?message=hello   (uses ChatModel directly, to compare with ChatClient)
    @GetMapping(value = "/raw", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> raw(@RequestParam String message) {
        return reply(() -> chatService.askRaw(message));
    }

    private ResponseEntity<String> reply(Supplier<String> call) {
        try {
            return ResponseEntity.ok(call.get());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body("Ollama is not reachable. Start Ollama and run: ollama pull llama3.2");
        }
    }
}
