# food-service (EcoBite)

Food listings and rescue claims. Port **8082**, database **MySQL** (`ecobite_food`).
Talks to `partner-service` (verify donor/charity, donor contact) and `impact-service` (record impact) through Eureka.

## Requirements
- JDK 21+, Maven (or IntelliJ's bundled Maven)
- MySQL 8+ running on `localhost:3306`
- Eureka server running (or activate the `local` Spring profile in both services)

## Database setup
Nothing to create by hand: the schema `ecobite_food` and its tables are created on first start.
Default connection is user `root` with an empty password. If your MySQL differs, set environment variables
(IntelliJ: Run > Edit Configurations > food-service > Environment variables):

| Variable           | Default                                   |
|--------------------|-------------------------------------------|
| `FOOD_DB_URL`      | `jdbc:mysql://localhost:3306/ecobite_food?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `FOOD_DB_USER`     | `root`                                    |
| `FOOD_DB_PASSWORD` | *(empty)*                                 |

Tables: `food_listings`, `rescue_claims` (see `database/food_service_schema.sql`).

## Run
```
mvn -f food-service/pom.xml spring-boot:run  # from repository root
```
Swagger: http://localhost:8082/swagger-ui.html

## API (unchanged, through the gateway on :8080)
- `POST|GET /api/listings`, `GET|PUT|DELETE /api/listings/{id}`, `GET /api/listings/search?category=&maxWeight=`
- `POST /api/claims` `{listingId, charityId}` -> returns pickup code and donor name/phone/address
- `PUT /api/claims/{id}/complete` with JSON body `{"pickupCode":"1234"}` (use the actual code returned at reservation)
