package com.craft.aiservice.controller;

import com.craft.aiservice.dto.AskRequest;
import com.craft.aiservice.service.DataService;
import com.craft.aiservice.service.QaService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final QaService qaService;
    private final DataService dataService;

    public AiController(QaService qaService, DataService dataService) {
        this.qaService = qaService;
        this.dataService = dataService;
    }

    // GET /ai/ask?question=How many orders does customer 101 order?
    @GetMapping(value = "/ask", produces = MediaType.TEXT_PLAIN_VALUE)
    public String askGet(@RequestParam String question) {
        return qaService.ask(question);
    }

    // POST /ai/ask   body: {"question": "Who orders what?"}
    @PostMapping(value = "/ask", produces = MediaType.TEXT_PLAIN_VALUE)
    public String askPost(@RequestBody AskRequest request) {
        return qaService.ask(request.question());
    }

    // The raw data the AI is given (works without Ollama, good for checking)
    @GetMapping(value = "/facts", produces = MediaType.TEXT_PLAIN_VALUE)
    public String facts() {
        return dataService.buildFacts();
    }
}
