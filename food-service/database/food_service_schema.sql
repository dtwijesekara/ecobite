-- OPTIONAL reference schema for food-service.
-- You do NOT need to run this: Spring/Hibernate creates the tables automatically
-- (spring.jpa.hibernate.ddl-auto=update). Use it to inspect the structure or create tables by hand.

CREATE DATABASE IF NOT EXISTS ecobite_food CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ecobite_food;

CREATE TABLE IF NOT EXISTS food_listings (
  id          BIGINT       NOT NULL AUTO_INCREMENT PRIMARY KEY,
  donor_id    BIGINT       NOT NULL,        -- id of the donor in partner-service (no foreign key: separate service)
  food_title  VARCHAR(255) NOT NULL,
  category    VARCHAR(30)  NOT NULL,
  weight_kg   DOUBLE       NOT NULL,
  expiry_time DATETIME(6)  NOT NULL,
  status      VARCHAR(20)  NOT NULL,        -- AVAILABLE | RESERVED | COLLECTED | EXPIRED
  version     BIGINT                         -- optimistic lock, stops two charities reserving the same food
);

CREATE TABLE IF NOT EXISTS rescue_claims (
  id           BIGINT      NOT NULL AUTO_INCREMENT PRIMARY KEY,
  listing_id   BIGINT      NOT NULL,
  charity_id   BIGINT      NOT NULL,        -- id of the charity in partner-service
  claimed_at   DATETIME(6) NOT NULL,
  pickup_code  VARCHAR(4)  NOT NULL,
  completed    BIT(1)      NOT NULL,
  CONSTRAINT fk_claim_listing FOREIGN KEY (listing_id) REFERENCES food_listings (id)
);
