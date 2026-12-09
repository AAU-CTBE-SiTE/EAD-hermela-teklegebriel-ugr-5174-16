# Lab 10: Eureka + API Gateway + Customer / Order microservices

| Service          | Port | Database / tech            | Eureka name        |
|------------------|------|----------------------------|--------------------|
| eureka-server    | 8761 | Eureka registry            | -                  |
| api-gateway      | 8080 | Spring Cloud Gateway       | api-gateway        |
| order-service    | 8081 | MongoDB `orderdb`          | order-service      |
| customer-service | 8082 | MySQL `customerdb`         | customer-service   |

Versions: Spring Boot 3.5.15, Spring Cloud 2025.0.3, Java 17+.

## Run order
1. Start MySQL and MongoDB.
2. eureka-server -> order-service -> customer-service -> api-gateway.
3. In the customer-service run configuration set the environment variable `DB_PASSWORD=<your mysql password>`.
4. Open http://localhost:8761 and check that the three services are UP.

## Test everything through the gateway (port 8080)
- `GET http://localhost:8080/customer-service/customers`
- `GET http://localhost:8080/order-service/orders`
- `GET http://localhost:8080/order-service/orders/customer/101`  (customer 101 has 4 orders)
- `GET http://localhost:8080/customer-service/customers/101/orders`  (customer + totalOrders + orders, customer-service calls order-service through Eureka)
- Actuator: `GET http://localhost:8080/actuator/routes` (or `/actuator/gateway/routes`)

Sample data: customers 101, 102, 103 are created by `customer-service/src/main/resources/data.sql`;
orders are created by `DataSeeder` in order-service the first time the collection is empty.

## Git (branch lab10)
```
cd lab10
git init -b lab10
git remote add origin git@github.com:AAU-CTBE-SiTE/EAD-hermela-teklegebriel-ugr-5174-16.git
git add .
git status
git commit -m "Lab 10: Eureka server, API gateway, customer and order microservices"
git push -u origin lab10
```
