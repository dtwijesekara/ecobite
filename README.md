# EcoBite Impact Service (`impact-service`)

Standalone Spring Boot MVC microservice (port `8083`) that records completed food-rescue claims from `food-service`, calculates estimated $\text{CO}_2\text{e}$ savings and meal equivalents, and serves aggregate impact statistics.

## Prerequisites
- JDK 21
- Maven
- MySQL running on `localhost:3306` (schema `ecobite_impact` is auto-created if permitted)

## Configuration
Environment variables (with local defaults):
- `IMPACT_DB_URL` (default: `jdbc:mysql://localhost:3306/ecobite_impact?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`)
- `IMPACT_DB_USER` (default: `root`)
- `IMPACT_DB_PASSWORD` (default: empty)
- `EUREKA_URL` (default: `http://localhost:8761/eureka`)

## Running & Testing
```powershell
# Run automated tests
mvn -f impact-service/pom.xml clean test

# Run locally without Eureka
mvn -f impact-service/pom.xml spring-boot:run -Dspring-boot.run.profiles=local

# Run with Eureka
mvn -f impact-service/pom.xml spring-boot:run
```
Swagger UI: `http://localhost:8083/swagger-ui.html`

## API Endpoints
- `POST /api/impact/records` — Idempotent record creation (`201 Created` on first insert, `200 OK` on identical replay, `409 Conflict` on conflicting payload for the same `claimId`, `400 Bad Request` on invalid input).
- `GET /api/impact/records` — List all impact records (`200 OK`).
- `GET /api/impact/summary` — Aggregate totals (`totalClaims`, `totalWeightKg`, `totalEstimatedCo2eKg`, `totalEstimatedMeals`; zeros when empty).

## Sustainability Factors (`DEMO-1.0`)
The current factors are **explicitly illustrative demo coefficients** (not empirical life-cycle measurements):
- `MEAT`: `27.0` kg $\text{CO}_2\text{e}$/kg
- `BAKED_GOODS`: `1.4` kg $\text{CO}_2\text{e}$/kg
- `PRODUCE`: `0.9` kg $\text{CO}_2\text{e}$/kg
- `CANNED`: `1.8` kg $\text{CO}_2\text{e}$/kg
- Meal estimate: `weightKg / 0.45` kg per meal

## Distributed Consistency Limitation
`food-service` completes a claim inside a local database transaction, calls `POST /api/impact/records`, and then commits. If `impact-service` is unavailable (`503`), `food-service` rolls back and can retry before expiry. If `impact-service` succeeds but `food-service` fails to commit locally, `impact-service` may temporarily overcount until retry. Idempotency on `claimId` prevents duplicate counting on retries.
