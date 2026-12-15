# EcoBite Manual QA & Database Verification Guide

## 1. Parallel Concurrency Race Test
Postman Collection Runner executes requests sequentially and cannot simulate race conditions. Execute two simultaneous requests against one fresh `AVAILABLE` listing:

1. Run **09a Create Fixture Listing for Race/Outage Test** in Postman to get `outageListingId`.
2. In Git Bash / terminal, run two parallel `POST /api/claims` calls:

```bash
LISTING_ID=<outageListingId>
CHARITY_ID=<charityId>

curl -i -s -X POST http://localhost:8080/api/claims \
  -H "Content-Type: application/json" \
  -d "{\"listingId\":$LISTING_ID,\"charityId\":$CHARITY_ID}" & \
curl -i -s -X POST http://localhost:8080/api/claims \
  -H "Content-Type: application/json" \
  -d "{\"listingId\":$LISTING_ID,\"charityId\":$CHARITY_ID}" & \
wait