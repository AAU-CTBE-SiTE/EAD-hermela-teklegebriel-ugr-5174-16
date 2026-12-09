# Lab 10: Config in Git, Eureka, API Gateway, Customer / Order / AI (Ollama) services

| Service | Port | Data | Notes |
|---|---|---|---|
| config-server | 8888 | reads `config-repo/*.yml` | configuration management (files live in Git) |
| eureka-server | 8761 | - | service discovery, dashboard at http://localhost:8761 |
| order-service | 8081 | MongoDB `orderdb` | orders per customer |
| customer-service | 8082 | MySQL `customerdb` | calls order-service through Eureka |
| ai-service | 8083 | reads both services | Q&A with Ollama (llama3.2) |
| api-gateway | 8080 | - | single entry point, routes `/<service-name>/**` |

## Before you run
1. Start MySQL and MongoDB.
2. Open `config-repo/customer-service.yml` and put YOUR MySQL root password in `password:`.
3. Install Ollama (https://ollama.com), then: `ollama pull llama3.2` (Ollama must be running).
4. Open the root `pom.xml` in IntelliJ (File > Open > choose `pom.xml` > Open as Project).

## Run order (each is a main class)
1. `ConfigServerApplication`
2. `EurekaServerApplication`
3. `OrderServiceApplication`
4. `CustomerServiceApplication`
5. `AiServiceApplication`
6. `ApiGatewayApplication`

Check http://localhost:8761: order-service, customer-service, ai-service and api-gateway should be UP.
Config check: http://localhost:8888/customer-service/default

## Test through the gateway (Postman), all on port 8080
- `GET /customer-service/customers`
- `GET /customer-service/customers/101/orders` (how many orders and what customer 101 ordered)
- `GET /order-service/orders/customer/102`
- `GET /ai-service/ai/facts` (the data the AI sees, works without Ollama)
- `GET /ai-service/ai/ask?question=How many orders does customer 101 order?`
- `GET /ai-service/ai/ask?question=Who orders what?`
- `GET /ai-service/ai/ask?question=Which customer ordered the most?`
- `POST /ai-service/ai/ask` with body `{"question":"What did customer 102 order?"}`

Sample data: customer 101 has 4 orders (Laptop, Mouse, Keyboard, Monitor), 102 ordered Samsung Galaxy x29, 103 ordered iPhone x2 and Charger x5.

## Config from GitHub instead of the local folder
After you push the `lab10` branch, run config-server with the VM option `-Dspring.profiles.active=git`.
It then clones the `config-repo` folder from the `lab10` branch on GitHub (private repo: set `GIT_USER` and `GIT_TOKEN`).

## Push
```
git init -b lab10
git add .
git commit -m "Lab 10: Eureka, API gateway, config server, Ollama AI service"
git remote add origin git@github.com:AAU-CTBE-SiTE/EAD-hermela-teklegebriel-ugr-5174-16.git
git push -u origin lab10
```
