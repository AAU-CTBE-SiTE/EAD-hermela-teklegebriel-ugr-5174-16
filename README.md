# Spring Boot Actuator + Admin Server demo

Requirements: JDK 17, Maven, MongoDB running on localhost:27017.

## Run order
1. Start MongoDB.
2. `cd AdminServer && mvn spring-boot:run`   -> http://localhost:8888
3. `cd OrderService && mvn spring-boot:run`  -> http://localhost:8081
4. `cd CustomerService && mvn spring-boot:run` -> http://localhost:8082

## Postman
- POST http://localhost:8081/api/orders
  body: {"customerId":"c1","product":"Laptop","amount":1200.0}
- GET  http://localhost:8081/api/orders/allorders
- GET  http://localhost:8081/api/orders/customer/c1
- PUT  http://localhost:8081/api/orders/{id}
- DELETE http://localhost:8081/api/orders/{id}

## Customer Service (port 8082, db: customerdb)
- POST http://localhost:8082/api/customers
  body: {"name":"Abebe","email":"abebe@mail.com","phone":"0911000000"}
- GET  http://localhost:8082/api/customers/allcustomers
- GET/PUT/DELETE http://localhost:8082/api/customers/{id}

## Actuator
- /actuator, /actuator/health, /actuator/info, /actuator/beans
- /actuator/metrics/jvm.memory.used
- /actuator/httpexchanges  (feeds the HTTP Traces tab in Admin)

## Demo ideas
- Change a logger level live in Admin -> Loggers.
- Stop MongoDB and watch the service go DOWN in Admin.
