# EcoBite Postman & QA Suite

## Startup Order
1. MySQL (`3306`)
2. Eureka Server (`8761`)
3. Partner Service (`8081` with `ECOBITE_ADMIN_KEY` set) & Impact Service (`8083`)
4. Food Service (`8082`)
5. API Gateway (`8080`) & Frontend (`3000`)

## Running the Collection
1. Import `EcoBite-Full-QA.postman_collection.json`, `EcoBite-Direct.postman_environment.json`, and `EcoBite-Gateway.postman_environment.json` into Postman.
2. Select **EcoBite — Direct Services**, open Environment Quick Look, and set `adminKey` in **Current Value** only (never save secrets in Initial Value or Git).
3. Run Folders **01 through 07** via Collection Runner (the collection uses `pm.execution.setNextRequest(null)` to halt immediately on prerequisite failures).
4. Switch to **EcoBite — API Gateway (8080)**, set `adminKey` in Current Value, and run Folders **01 through 08**.
5. Execute `manual-tests.md` for parallel concurrency, outage recovery, expiry (`410`), and MySQL evidence.

## Known System Limitations (Documented for QA & Viva)
- Food Service `ImpactClient` maps all remote Impact HTTP/network errors to `503 Service Unavailable`; inspect Impact logs to distinguish `400`/`409` from service downtime.
- No `GET /api/claims` endpoint exists in current Food Service; claim verification relies on `POST /api/claims` / `PUT /api/claims/{id}/complete` DTO responses and read-only SQL checks.
- Reserved listings that expire past `expiryTime` remain `RESERVED` (scheduler transitions `AVAILABLE` listings only).

## Evidence Log (Populate with Actual Executed Runs)

| Test ID | Commit / Date / Env | Request or Action | Expected | Actual | Pass/Fail/Pending | Evidence File | Owner |
|---|---|---|---|---|---|---|---|
| T01 | | Register donor & charity | `201 PENDING` | | Pending | | |
| T02 | | Approve & reject partners (`X-Admin-Key`) | `200 VERIFIED` / `REJECTED` | | Pending | | |
| T03 | | Create & search 5kg `BAKED_GOODS` listing | `201 AVAILABLE` | | Pending | | |
| T04 | | Claim listing & reject wrong 4-digit pickup code | `201`, then `403` (no impact) | | Pending | | |
| T05 | | Complete claim with valid code + repeat completion | `200 COLLECTED`, +7kg CO2e, +11.11 meals (1 record) | | Pending | | |
| T06 | | Direct Impact identical (`200/201`) & conflicting (`409`) replay | Summary unchanged | | Pending | | |
| T07 | | Negative cases (`400`, `403`, `404`, `409`) | Exact HTTP status codes | | Pending | | |
| T08 | | Concurrent reservation (2 parallel `curl` requests) | One `201`, one `409`; 1 DB claim | | Pending | | |
| T09 | | Impact outage during complete, then restart & retry | `503` + rollback, then `200` + 1 Impact row | | Pending | | |
| T10 | | Gateway (`8080`) routing & browser (`3000`) CORS | All routes pass | | Pending | | |