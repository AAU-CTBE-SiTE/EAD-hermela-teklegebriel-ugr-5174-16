# Lab 12: Spring AI with Ollama

A small Spring Boot application that sends questions to a local AI model (Ollama, `llama3.2`) through Spring AI, and returns the answer over a REST API.

| | |
|---|---|
| Spring Boot | 3.5.15 |
| Spring AI | 1.1.8 (`spring-ai-starter-model-ollama`) |
| Java | 17+ |
| Model | `llama3.2` running locally in Ollama |
| Port | 8080 |

## How it works

```
Client (Postman / curl)
        |  HTTP
        v
ChatController  -->  ChatService  -->  ChatClient  -->  OllamaChatModel  -->  Ollama (localhost:11434)
   /ai/chat            (your logic)    (fluent API)      (ChatModel impl.)       runs llama3.2
   /ai/raw   ------------------------------------------>  ChatModel
```

## Project structure

```
spring-ai-lab/
├── pom.xml                                   dependencies (web + Ollama starter + Spring AI BOM)
└── src/main
    ├── resources/application.properties      Ollama address, model, temperature
    └── java/com/craft/springai
        ├── SpringAiApplication.java          starts the app
        ├── controller/ChatController.java    REST endpoints
        ├── service/ChatService.java          ChatClient + ChatModel (constructor injection)
        └── dto/ChatRequest.java              JSON body: {"message": "..."}
```

---

## Task 1: Run and test an Ollama model without Spring

| Step | Command | Expected result |
|---|---|---|
| Download the model (once, about 2 GB) | `ollama pull llama3.2` | `success` |
| Check it is installed | `ollama list` | `llama3.2:latest` is listed |
| Chat in the terminal | `ollama run llama3.2` | type a question, `/bye` to exit |
| Check the server | `curl http://localhost:11434` | `Ollama is running` |
| Call the REST API | see below | JSON reply with `"done":true` |

```
curl http://localhost:11434/api/chat -d '{
  "model": "llama3.2",
  "messages": [{"role": "user", "content": "What is Spring Boot?"}],
  "stream": false
}'
```
This is the same HTTP call that Spring AI makes for us in the next tasks.

## Task 2: Spring Boot project with the Ollama starter

**Dependencies (`pom.xml`)**

| Dependency | Why |
|---|---|
| `spring-boot-starter-web` | REST controller |
| `spring-ai-starter-model-ollama` | Ollama chat model + auto-configuration |
| `spring-ai-bom` (dependencyManagement) | keeps all Spring AI versions consistent |

**Settings (`application.properties`)**
```
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3.2
spring.ai.ollama.chat.options.temperature=0.7
```
`temperature` controls creativity: lower gives more predictable answers, higher gives more varied ones.

## Task 3: Key concepts

| Concept | What it is | In this project |
|---|---|---|
| **ChatModel** | The core Spring AI interface for talking to a chat model. `call(Prompt)` returns a `ChatResponse`, and `call(String)` returns plain text. It does not depend on one provider. | `chatModel.call(message)` in `askRaw` |
| **OllamaChatModel** | The implementation of `ChatModel` for Ollama. It sends the prompt to Ollama's `/api/chat` endpoint using the model and options from `spring.ai.ollama.*`, and converts the reply to a `ChatResponse`. | the bean Spring creates for you |
| **ChatClient** | A higher-level fluent API built on a `ChatModel`: `prompt().user(...).call().content()`. It adds a default system prompt, templates, streaming, structured output and advisors, so there is less code to write. | `chatClient.prompt()...` in `ask` |
| **Auto-configuration** | Spring Boot creates beans automatically when it sees a starter on the classpath. It reads `spring.ai.ollama.*` and builds the Ollama client and the `OllamaChatModel`, and it also creates a `ChatClient.Builder`. We never write `new OllamaChatModel(...)`. | add the starter plus properties, then inject |

```
properties  -->  auto-configuration  -->  OllamaChatModel (a ChatModel)  -->  ChatClient.Builder  -->  your ChatClient
```

**ChatModel vs ChatClient:** `ChatModel` is the low-level contract and gives raw access to the model. `ChatClient` wraps it with convenience features. In this lab, `/ai/raw` uses `ChatModel` with no system prompt, and `/ai/chat` uses `ChatClient` with a system prompt, so the answers differ in style.

## Task 4: Constructor injection

`ChatService` receives its dependencies through the constructor, with no `@Autowired` needed:

```java
public ChatService(ChatClient.Builder builder, ChatModel chatModel) {
    this.chatModel = chatModel;
    this.chatClient = builder
            .defaultSystem("You are a helpful assistant for university students. Keep answers short and clear.")
            .build();
}
```
Constructor injection keeps the fields `final` and makes the class easy to test, because the dependencies are visible and can be replaced with mocks.

## Task 5: REST endpoints

| Method | URL | Input | Uses |
|---|---|---|---|
| GET | `/ai/chat?message=...` | query parameter `message` | ChatClient |
| POST | `/ai/chat` | JSON body `{"message": "..."}` | ChatClient |
| GET | `/ai/raw?message=...` | query parameter `message` | ChatModel directly |

If Ollama is not running, the endpoints answer with status **503** and a hint.

**Test with curl**
```
curl "http://localhost:8080/ai/chat?message=What%20is%20dependency%20injection?"

curl -X POST http://localhost:8080/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"Explain Spring Boot in two sentences"}'

curl "http://localhost:8080/ai/raw?message=hello"
```

**Test with Postman**
- GET: URL `http://localhost:8080/ai/chat`, under *Params* add key `message` with your question.
- POST: URL `http://localhost:8080/ai/chat`, under *Body* choose *raw* and *JSON*, and enter `{"message": "What is Spring AI?"}`.


## Git: branch lab12
```
git init -b lab12
git add .
git commit -m "Lab 12: Spring AI with Ollama, ChatClient service, REST endpoint"
git remote add origin git@github.com:AAU-CTBE-SiTE/EAD-hermela-teklegebriel-ugr-5174-16.git
git push -u origin lab12
```