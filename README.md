# Lab 10: Config in Git, Eureka, API Gateway, Customer / Order / AI (Ollama) services

| Service | Port | Data | Notes |
|---|---|---|---|
| config-server | 8888 | reads `config-repo/*.yml` | configuration management (files live in Git) |
| eureka-server | 8761 | - | service discovery, dashboard at http://localhost:8761 |
| order-service | 8081 | MongoDB `orderdb` | orders per customer |
| customer-service | 8082 | MySQL `customerdb` | calls order-service through Eureka |
| ai-service | 8083 | reads both services | Q&A with Ollama (llama3.2) |
| api-gateway | 8080 | - | single entry point, routes `/<service-name>/**` |


