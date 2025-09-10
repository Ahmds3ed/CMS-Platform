# CMS Platform (Java 21 • Spring Boot • Microservices)

A minimal-but-real CMS backend demonstrating a **content management system** and a **discovery/search** layer with proper service boundaries.

- **Language/Frameworks:** Java 21, Spring Boot 3.5.5, Spring Cloud 2025
- **Style:** Microservices + Kafka events + Elasticsearch
- **Local Infra:** Postgres, Kafka/ZooKeeper, Elasticsearch, (MinIO + Keycloak placeholders)
- **Discovery:** Eureka
- **Edge:** Spring Cloud Gateway (routing by service-id via Eureka)

---

## What’s implemented 

### Services
| Service | Purpose | Port | Key Endpoints |
|---|---|---:|---|
| **discovery-service** | Eureka server | **8761** | Web UI at `/` to see registered services |
| **api-gateway** | Single entrypoint; routes via Eureka (`lb://…`) | **8088** | Proxies `/api/v1/**` to downstream services |
| **content-service** | CRUD for programs (podcasts, documentaries) in Postgres; emits Kafka `content.events` | **8081** | `POST/GET/PUT/DELETE /api/v1/contents[/:{id}]`, `GET /api/v1/contents?page&size` |
| **search-service** | **Real** search backed by Elasticsearch; consumes Kafka events; fetches full content via Feign and indexes | **8083** | `GET /api/v1/search?q=&page=&size=`, `GET /api/v1/search/admin/reindex` |
| **media-service** | **Placeholder** presign API (no real S3/MinIO call yet) | **8082** | `POST /api/v1/media/presign` |
| **ingestion-service** | **Placeholder** YouTube import stub | **8084** | `POST /api/v1/ingestion/youtube/{videoId}` |

### Data model (content-service)
- `Content`: `id, title, description, type(PODCAST|DOCUMENTARY), language, durationSeconds, publishDate, category, assets[], version`
- `ContentAsset`: `id, content_id, assetType(THUMBNAIL|AUDIO|VIDEO), objectKey, mimeType`
  > JSON recursion fixed with `@JsonIgnore` on the `Content` backref.

### Eventing
- Topic: `content.events`
- Payload: `ContentEvent(eventType, contentId, title, language, occurredAt)`
- Producer: content-service (on create/update/delete) → JSON to Kafka
- Consumer: search-service → fetch content via Feign → index in Elasticsearch

### Search
- Index: `contents` (auto-created with mapping on startup or first call)
- Fields searched: `title^3`, `description`, `category`, `language`

### Gateway + Discovery
- `api-gateway` uses **Eureka** and routes with `lb://content-service`, `lb://search-service`, etc.
- Dev-friendly discovery settings: `prefer-ip-address: true`, `ip-address: 127.0.0.1` to avoid Windows hostname issues.

---

## Prerequisites

- Java **21**, Maven **3.9+**
- Docker Desktop (for Postgres/Kafka/Elasticsearch)
- Ports free: **5432**, **9092**, **9200**, **8761**, **8081/2/3/4/8**

> If 5432 is in use, change the Postgres host port in `deploy/docker-compose.yml` (e.g., `55432:5432`) **and** update `spring.datasource.url` for content-service accordingly.

---

## Run it locally

### 1) Start Infra
```bash
cd deploy
docker compose up -d
# Wait until Elasticsearch is green and Kafka is up
docker compose ps
```

Check health:
```bash
curl http://localhost:9200    # ES cluster JSON
```

### 2) Build
```bash
cd ..
mvn -T1C clean install
```

### 3) Run services (order matters in dev)
```bash
# terminal 1
mvn -pl discovery-service spring-boot:run

# terminal 2
mvn -pl content-service spring-boot:run

# terminal 3
mvn -pl search-service spring-boot:run

# terminal 4 (optional: media & ingestion)
mvn -pl media-service spring-boot:run
mvn -pl ingestion-service spring-boot:run

# terminal 5 (gateway)
mvn -pl api-gateway spring-boot:run
```

> Verify in Eureka UI: http://localhost:8761 — all services should show **UP** with **127.0.0.1:port**.

---

## Try it

### Create content (via Gateway)
```bash
curl -X POST http://localhost:8088/api/v1/contents   -H "Content-Type: application/json"   -d '{
    "title":"In-depth with Thmanyah",
    "description":"Long-form interview...",
    "type":"PODCAST",
    "language":"ar",
    "durationSeconds":3600,
    "publishDate":"2025-08-01T00:00:00Z",
    "category":"Culture",
    "assets":[{"assetType":"THUMBNAIL","objectKey":"thumbs/demo.png","mimeType":"image/png"}]
  }'
```

### Search it (via Gateway)
```bash
curl "http://localhost:8088/api/v1/search?q=Thmanyah&page=0&size=10"
```


### Postman
Import these files:
- **Collection (Gateway):** `CMS Platform.postman_collection`

---

## Configuration Highlights

- **content-service** (Postgres):
    - `spring.datasource.url=jdbc:postgresql://127.0.0.1:5432/cms?sslmode=disable`
    - `spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect`
- **Kafka**:
    - Broker advertises `localhost:9092` for host clients (see `docker-compose.yml`)
    - Producers use `JsonSerializer`, consumers use `JsonDeserializer` with trusted package
- **Elasticsearch**:
    - `spring.elasticsearch.uris=http://127.0.0.1:9200`
    - Index auto-create on startup/first request; admin `/reindex` available
- **Eureka** (every service):
    - `eureka.instance.prefer-ip-address=true` + `ip-address=127.0.0.1` (avoid Windows hostname issues)

---

## Troubleshooting

- **Gateway 503** on `/api/v1/contents`  
  Service isn’t registered or registered with an unreachable hostname. Ensure Eureka shows `127.0.0.1:8081` for `CONTENT-SERVICE`.

- **Kafka `LEADER_NOT_AVAILABLE`**  
  First minute after broker start is OK; topic is auto-created (`content.events`). If needed, create manually with `kafka-topics` CLI inside the container.

- **Kafka `SerializationException: StringSerializer`**  
  Fixed by configuring JSON serializer/ deserializer in producer/consumer.

- **Postgres `Connection reset` / `Unable to determine Dialect`**  
  Ensure DB is up; use `127.0.0.1` in JDBC URL; if port changed, update the URL.

- **Elasticsearch `NoSuchIndexException`**  
  Call `/api/v1/search/admin/reindex` once; or just hit `/api/v1/search` after creating content—the service now ensures the index exists.

---

## Project structure (top-level)
```
cms-platform/
├─ common/                 # Shared DTOs + Events
├─ discovery-service/      # Eureka server
├─ api-gateway/            # Spring Cloud Gateway (Eureka-backed)
├─ content-service/        # JPA/Postgres + Kafka producer
├─ search-service/         # Kafka consumer + Elasticsearch + Feign
├─ media-service/          # Placeholder presign
├─ ingestion-service/      # Placeholder ingestion
└─ deploy/                 # docker-compose for infra
```

---

## Roadmap (phased)

### Phase 1 — Hardening & Dev Experience
- Add **Flyway** for DB migrations; seed initial metadata/taxonomy
- **Testcontainers**-based integration tests (Postgres, Kafka, ES)
- **Spring Boot Test** slices + REST Assured
- Health/readiness probes per service; `/actuator` Prometheus scrape
- Improve error handling & validation responses

### Phase 2 — Production Features
- **AuthN/AuthZ** via Keycloak (OIDC): JWT validation at Gateway; roles for editors vs public
- **Media-service (real)**: MinIO/S3 SDK presign, upload callbacks, thumbnail extract, attach assets to content
- **Ingestion-service (real)**: YouTube API -> normalize -> create content + emit events
- **Search**: analyzers (Arabic), synonyms, filters (type/language/category), sort by recency/popularity, highlighting
- **Schema evolution**: Avro/Confluent Schema Registry for `content.events`
- **Outbox pattern** for content-service (transactional event publishing)
- **Resilience**: retries/backoff, DLQ for Kafka, idempotency keys on writes

### Phase 3 — Ops & Scale
- **Observability**: OpenTelemetry traces across services; Grafana dashboards
- **CI/CD**: GitHub Actions pipelines, Docker images, SBOM
- **Kubernetes** manifests/Helm charts; autoscaling
- **Rate limiting** and **caching** at Gateway (Redis)
- **Workflows**: content lifecycle (draft → review → publish), audit trails

---

