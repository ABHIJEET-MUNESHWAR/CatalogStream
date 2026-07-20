# CatalogStream — Engineering Evaluation

How CatalogStream satisfies each production-grade engineering guideline. File references use
workspace-relative paths.

| # | Guideline | How CatalogStream satisfies it |
|--:|-----------|------------------------------|
| 1 | SOLID principles | Each normalization step is a single-responsibility `NormalizationStage`; the pipeline is open for extension (add a stage) and closed for modification. Services depend on ports, not implementations (DIP). |
| 2 | Microservice boundaries | One bounded context: catalog ingestion. Peers (PriceForge, VendorSync) are separate deployables communicating via Kafka events. |
| 3 | Partitioning & sharding | `product` is hash-partitioned into 16 partitions in `V1__init.sql`; the `vendor-feed` topic uses 24 partitions for parallel feed ingestion. |
| 4 | Timeouts & retries | `ResilienceFacade` applies per-call `TimeLimiter` + `Retry` to every outbound dependency (LLM enricher uses an 800 ms budget). |
| 5 | Fault tolerance / circuit breaking / rate limiting | Facade decorates Bulkhead + RateLimiter + CircuitBreaker; Redis/Kafka failures degrade gracefully to Caffeine + the durable store. |
| 6 | Error handling & recovery | Typed domain exceptions (`ProductNotFoundException`, `InvalidFeedException`) mapped to GraphQL error types by `GraphQlExceptionResolver`. Poison Kafka records are skipped, not swallowed silently. |
| 7 | GraphQL over REST | All external APIs are GraphQL (`schema.graphqls`, `CatalogGraphQlController`). |
| 8 | ≥85% meaningful test coverage | 42 unit tests; JaCoCo gate enforces ≥85% line coverage on domain + application. |
| 9 | Event-driven / CQRS | Feed items arrive as Kafka events; upserts emit `ProductUpsertedEvent`. Reads (`product`, `productsByVendor`) and writes (`ingestFeed`) are separate paths. |
| 10 | Modularity | Layered packages: `domain` → `application` → `adapter` → `infrastructure`, dependencies inward only. |
| 11 | Canonical, well-chosen libraries | Spring Boot BOM, resilience4j, Micrometer, Flyway, Caffeine — no ad-hoc reinvention. |
| 12 | Generative / agentic AI | `ProductEnricherPort` seam; `LlmProductEnricher` calls an LLM to generate product descriptions, always with the deterministic `HeuristicProductEnricher` fallback. |
| 13 | Idiomatic language use | Java 21 records, sealed `DomainEvent`, enums, virtual threads, value objects. |
| 14 | Generics | Generic `ResilienceFacade.execute(...)` works for any return type; normalization stages compose generically. |
| 15 | Anchor framework | N/A (Spring Boot is the anchor). |
| 16 | Performance | Fixed-point `long` money, allocation-light pure pipeline, SHA-256 content-hash idempotency, ZGC, two-tier cache; JMH benchmark for the hot path. |
| 17 | Async runtime | Non-blocking Kafka listeners, `@EnableAsync`, virtual-thread executor inside the resilience facade. |
| 18 | Parallel / concurrent / batch | Partitioned Kafka consumers ingest feeds in parallel (`concurrency`); batched, ordered JDBC inserts (`hibernate.jdbc.batch_size`); lz4-compressed producer batching. |
| 19 | Logging & observability | Structured `tracing`/SLF4J logs, Micrometer metrics, Prometheus scrape, OTLP traces, Grafana dashboard. |
| 20 | Edge cases | Negative price/quantity clamping, whitespace/length title normalization, unknown-category slugging, idempotent unchanged no-ops, empty-pipeline rejection — all unit-tested. |
| 21 | Composability | Pipeline stages, ports/adapters, and the resilience facade are all independently composable units. |
| 22 | Clear interfaces | Inbound use-case ports and outbound SPI ports are small, intention-revealing interfaces. |
| 23 | Type safety | Value objects make illegal states unrepresentable; `Money`, `ProductId`, `CanonicalProduct` validate on construction. |
| 24 | Benchmarks & complexity | JMH `NormalizationBenchmark`; complexity table in the README. |
| 25 | CI/CD | GitHub Actions (`.github/workflows/ci.yml`): build, test, coverage gate, Docker image build. |
| 26 | Docker | Multi-stage `Dockerfile` (non-root, JRE runtime, healthcheck) + `docker-compose.yml` for the full stack. |
| 27 | Postman collection | `postman_collection.json` with all GraphQL operations and actuator probes. |
| 28 | Self-evaluation | This document. |
| 29 | Config & secrets | Externalized via `application.yml` + environment variables (12-factor); no secrets in code. |
| 30 | Documentation | README with architecture diagrams, API examples, and this evaluation. |

## Verification

```bash
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
./mvnw verify        # 42 tests pass; JaCoCo ≥85% gate on domain+application; BUILD SUCCESS
```
