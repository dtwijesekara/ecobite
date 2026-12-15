# eureka-server

Service discovery for EcoBite. Port **8761**, no database.

## Run (Windows PowerShell, JDK 21 + Maven)
```
cd eureka-server
mvn clean test
mvn spring-boot:run
```
Dashboard: http://localhost:8761  |  Registry API: http://localhost:8761/eureka/apps

Start this **first**, then partner-service (8081), impact-service (8083), food-service (8082), api-gateway (8080).

## What other services need
```
eureka.client.service-url.defaultZone=${EUREKA_URL:http://localhost:8761/eureka}
spring.application.name=<partner-service | food-service | impact-service | api-gateway>
```
Logical names are used for calls and gateway routes (`http://partner-service`, `lb://food-service`).

## Config
| Property | Default | Note |
|---|---|---|
| `EUREKA_URL` | `http://localhost:8761/eureka` | override on other machines |
| `EUREKA_SELF_PRESERVATION` | `false` | demo setting; use `true` in production |
