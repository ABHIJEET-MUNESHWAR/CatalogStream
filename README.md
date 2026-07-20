# CatalogStream

[![CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](.github/workflows/ci.yml)
[![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![GraphQL](https://img.shields.io/badge/API-GraphQL-E10098?logo=graphql&logoColor=white)](src/main/resources/graphql/schema.graphqls)
[![Coverage](https://img.shields.io/badge/coverage-%E2%89%A585%25-brightgreen)](EVALUATION.md)
[![License](https://img.shields.io/badge/license-MIT-blue)](LICENSE)

**CatalogStream** is a production-grade, large-scale **vendor-feed catalog ingestion** service. It
consumes tens of thousands of messy vendor product records off Kafka, normalizes them through a
composable pipeline into a canonical schema, and idempotently upserts them into a partitioned store
with a read-through cache — the backbone of a marketplace catalog.

## Table of Contents

- [Highlights](#highlights)
- [Architecture](#architecture)
- [Ingestion Pipeline](#ingestion-pipeline)
- [Normalization Stages](#normalization-stages)
- [API](#api)
- [Running Locally](#running-locally)
- [Complexity](#complexity)
- [Testing](#testing)
- [Observability](#observability)
- [Engineering Guidelines](#engineering-guidelines)

## Highlights

- **Idempotent ingestion** — a SHA-256 content hash of the business-meaningful fields drives
  create / update / unchanged detection, so re-delivered feed items are cheap no-ops.
- **Composable normalization** — each cleaning step is a pure `NormalizationStage`; the pipeline is
  open for extension, closed for modification.
- **Two-tier cache** — Caffeine L1 + Redis L2, best-effort, so a cache outage degrades latency, not
  availability.
- **Resilient AI seam** — `ProductEnricherPort` generates descriptions via an LLM, always falling
  back to a deterministic heuristic behind a timeout + retry + circuit breaker.
- **Scale-ready storage** — hash-partitioned `product` table (16 partitions) and a 24-partition
  Kafka feed topic for parallel ingestion.

## Architecture

```mermaid
flowchart LR
    subgraph Vendors
        F[Vendor feeds]
    end
    F -->|vendor-feed topic| K[(Kafka)]
    K --> L[FeedKafkaListener]
    L --> S[CatalogIngestionService]
    S --> P[NormalizationPipeline]
    S --> E[ProductEnricherPort]
    E -.LLM.-> AI[(LLM)]
    E -.fallback.-> H[HeuristicEnricher]
    S --> R[(Postgres\nhash-partitioned)]
    S --> C[(Redis L2 + Caffeine L1)]
    S -->|product-upserted| K
    G[GraphQL API] --> Q[CatalogQueryService]
    Q --> C
    Q --> R
```

Layered, hexagonal packaging with dependencies pointing inward only:

```mermaid
flowchart TB
    A[adapter\nin: graphql, messaging\nout: jpa, redis, kafka, ai] --> AP[application\nports + services]
    INF[infrastructure\nconfig, resilience, observability] --> AP
    AP --> D[domain\nmodel, normalize, event, exception]
```

## Ingestion Pipeline

| Step | Component | Responsibility |
|------|-----------|----------------|
| 1 | `FeedKafkaListener` | Consume + deserialize a feed item; skip poison records |
| 2 | `NormalizationPipeline` | Clean title / price / inventory / category into a draft |
| 3 | `ProductEnricherPort` | Fill missing description (LLM or heuristic) |
| 4 | content hash | Fingerprint business fields for idempotency |
| 5 | `ProductRepository` | Upsert only when created or materially changed |
| 6 | `ProductCache` | Warm the two-tier cache |
| 7 | `CatalogEventPublisher` | Emit `ProductUpsertedEvent` on change |

## Normalization Stages

| Stage | Transformation |
|-------|----------------|
| `TitleNormalizationStage` | Trim, collapse whitespace, cap at 160 chars |
| `PriceNormalizationStage` | Clamp negative price to zero |
| `InventoryNormalizationStage` | Clamp negative ("unknown") quantity to zero |
| `CategoryMappingStage` | Map vendor labels to canonical taxonomy, else slug-normalize |

Availability (`IN_STOCK` / `LIMITED` / `SOLD_OUT` / `UNKNOWN`) is then derived from the normalized
quantity, and a stable content hash is computed.

## API

GraphQL at `POST /graphql` (GraphiQL enabled at `/graphiql`). See
[`schema.graphqls`](src/main/resources/graphql/schema.graphqls).

```graphql
mutation {
  ingestFeed(feed: {
    vendorId: "acme-tours", sku: "SKU-1001", title: "  Grand   Sunset Cruise ",
    description: "", priceMinor: 4999, currency: "USD", quantity: 7, category: "Tours"
  }) {
    status        # CREATED | UPDATED | UNCHANGED
    changed
    product { id title description price availability category }
  }
}

query {
  productsByVendor(vendorId: "acme-tours", limit: 25) {
    id title price availability category updatedAt
  }
}
```

## Running Locally

```bash
# Full stack (Postgres, Redis, Kafka, app, Prometheus, Alertmanager, Grafana)
docker compose up --build

# Or build & test the service alone
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64
./mvnw verify
```

The service listens on **:8081**; Prometheus on :9090, Grafana on :3000.

## Complexity

| Operation | Time | Notes |
|-----------|------|-------|
| Normalize one feed item | Θ(n) in title length | Pure, allocation-light |
| Content hash | Θ(n) SHA-256 over business fields | JVM-native digest |
| Idempotent upsert | O(1) amortized | Single PK lookup + conditional write |
| Product read | O(1) | Cache hit; PK fallback on miss |
| Vendor listing | O(k log k) | Index range scan on `(vendor_id, updated_at)` |

## Testing

42 unit tests across domain + application; JaCoCo enforces ≥85% line coverage (gate scoped to
`domain` + `application`, excluding adapters/infrastructure/benchmark).

```
Tests run: 42, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Includes a JMH micro-benchmark (`NormalizationBenchmark`) for the normalization hot path.

## Observability

- Micrometer metrics tagged with `service=catalogstream`, exported to Prometheus at
  `/actuator/prometheus`.
- Custom timers: `catalogstream.feed.ingest`; counter `catalogstream.feed.unchanged`.
- OTLP trace export + SLF4J logs carrying `traceId` / `spanId`.
- Prometheus alerts + Grafana dashboard under [`monitoring/`](monitoring).

## Engineering Guidelines

See [EVALUATION.md](EVALUATION.md) for a point-by-point mapping to all 30 production-grade
engineering guidelines.
