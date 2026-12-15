# eureka-server

Service discovery for EcoBite. Port 8761, no database.

## Run
Requires JDK 21 and Maven.

```
mvn spring-boot:run
```

Dashboard: http://localhost:8761
Registry: http://localhost:8761/eureka/apps
Health: http://localhost:8761/actuator/health

Start before partner-service, impact-service and food-service.

## Configuration
| Variable | Default |
|---|---|
| `EUREKA_URL` | `http://localhost:8761/eureka` |
| `EUREKA_SELF_PRESERVATION` | `false` |

## Registered services
| Eureka name | Port |
|---|---|
| PARTNER-SERVICE | 8081 |
| FOOD-SERVICE | 8082 |
| IMPACT-SERVICE | 8083 |

food-service resolves `http://partner-service` and `http://impact-service` through this registry.

## Test
```
mvn test
```
Checks that the server starts, `/actuator/health` is `UP`, `/eureka/apps` responds, and the dashboard is served.

## Design notes
- Standalone server: `register-with-eureka=false` and `fetch-registry=false`, because it is the only registry node.
- Self-preservation is off so a stopped service disappears quickly during demos. Turn it on (`EUREKA_SELF_PRESERVATION=true`) in production so a network blip does not evict healthy instances.
- The read-only response cache is disabled so new registrations show immediately.
- The dashboard and registry have no authentication; add Spring Security before any non-local deployment.

## Demo: showing an outage
By default a stopped client stays listed for about 90 seconds. For a faster demo, start each client with
`EUREKA_INSTANCE_LEASE_RENEWAL_INTERVAL_IN_SECONDS=5` and `EUREKA_INSTANCE_LEASE_EXPIRATION_DURATION_IN_SECONDS=15`.
