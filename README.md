# Distributed Tracing

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![OpenTelemetry](https://img.shields.io/badge/OpenTelemetry-1.40-000000?logo=opentelemetry&logoColor=white)](https://opentelemetry.io/)
[![Jaeger](https://img.shields.io/badge/Jaeger-All--in--one-F46800?logo=jaeger&logoColor=white)](https://www.jaegertracing.io/)
[![Gradle](https://img.shields.io/badge/Gradle-8.5-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

A **production-style** demo of **distributed tracing** with **OpenTelemetry** and **Jaeger**: three microservices (api-gateway → service-a → service-b) propagate trace context over HTTP and export spans via **OTLP** to Jaeger. One request produces a single end-to-end trace. Run everything with **one Docker Compose command**.

---

## Features

| Feature | Description |
|--------|-------------|
| **Distributed trace** | One HTTP request flows through gateway → service-a → service-b; a single trace with multiple spans in Jaeger |
| **W3C Trace Context** | Manual propagation of `traceparent` header; service-a and service-b extract context and create child spans |
| **OTLP export** | All services export spans to Jaeger over gRPC (OTLP); configurable via `OTEL_EXPORTER_OTLP_ENDPOINT` |
| **Docker-first** | `docker compose up -d --build` runs Jaeger + all three apps; profile `docker` uses in-network hostnames |
| **No agent** | Pure SDK usage: programmatic span creation, `OtlpGrpcSpanExporter`, and servlet filters for context extraction |
| **Java 21** | LTS; compatible with current Spring Boot and OpenTelemetry Java SDK |

---

## Architecture

```mermaid
flowchart LR
    subgraph Clients
        C[HTTP Client]
    end
    subgraph "api-gateway :8080"
        GW[TraceController]
        GWS[TraceService]
    end
    subgraph "service-a :8081"
        A[TraceController]
        AS[TraceService]
        AF[TracingFilter]
    end
    subgraph "service-b :8082"
        B[TraceController]
        BF[TracingFilter]
    end
    subgraph "Jaeger"
        J[Collector OTLP :4317]
        UI[Jaeger UI :16686]
    end
    C -->|"GET /api/trace"| GW
    GW --> GWS
    GWS -->|"traceparent"| A
    AF --> AS
    AS -->|"traceparent"| B
    BF --> B
    GW -.->|spans| J
    A -.->|spans| J
    B -.->|spans| J
    J --> UI
```

**Flow:** Client calls `GET /api/trace` on the gateway. The gateway creates a span, calls service-a with a `traceparent` header, and returns the response. Service-a’s filter extracts the context and creates a child span; service-a then calls service-b with the same propagation. Service-b’s filter creates another child span. All spans are exported to Jaeger via OTLP, so one trace groups the full request path.

---

## Tech Stack

| Layer | Technology |
|-------|------------|
| **Language** | Java 21 |
| **Framework** | Spring Boot 3.2 (Web, Actuator) |
| **Tracing** | OpenTelemetry Java SDK 1.40 (API, SDK, OTLP exporter) |
| **Propagation** | W3C Trace Context (`traceparent`); manual inject/extract |
| **Backend** | Jaeger All-in-One (OTLP gRPC on 4317, UI on 16686) |
| **Build** | Gradle 8.5 (Kotlin DSL), multi-module |
| **Runtime** | Docker, Docker Compose |

---

## Quick Start

### Prerequisites

- **Docker** and **Docker Compose**

### Run the full stack

```bash
git clone https://github.com/NullPoint3rDev/distributed-tracing.git
cd distributed-tracing
docker compose up -d --build
```

Wait for all containers to be up (first build may take a few minutes). Then:

| What | URL |
|------|-----|
| **API** | http://localhost:8080/api/trace |
| **Jaeger UI** | http://localhost:16686 |

### Verify

```bash
# Call the API (returns JSON from service-b)
curl -s http://localhost:8080/api/trace

# Open Jaeger UI → select service "api-gateway" → Find Traces
# You should see one trace with spans from api-gateway, service-a, and service-b
```

### Stop

```bash
docker compose down
```

---

## Running locally (without Docker)

1. **Start Jaeger** (e.g. with Docker):
   ```bash
   docker run -d --name jaeger -p 16686:16686 -p 4317:4317 \
     -e COLLECTOR_OTLP_ENABLED=true jaegertracing/all-in-one:latest
   ```

2. **Run each service** (three terminals):
   ```bash
   ./gradlew :service-b:bootRun
   ./gradlew :service-a:bootRun
   ./gradlew :api-gateway:bootRun
   ```

3. **Call** `http://localhost:8080/api/trace` and check Jaeger at http://localhost:16686.

Default config uses `http://localhost:4317` for OTLP and `http://localhost:8081` / `http://localhost:8082` for service URLs (see `application.yml` in each module).

---

## Configuration

| Environment variable | Description | Default |
|---------------------|-------------|---------|
| `OTEL_EXPORTER_OTLP_ENDPOINT` | OTLP gRPC endpoint for span export | `http://localhost:4317` |
| `SPRING_PROFILES_ACTIVE` | Set to `docker` when running in Docker Compose | (none) |

With profile `docker`, service URLs are overridden via `application-docker.yml` (e.g. `http://service-a:8081`, `http://service-b:8082`).

---

## API

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/api/trace` | Triggers the full chain: gateway → service-a → service-b. Returns JSON from service-b (`service`, `timestamp`). |

Health (Actuator): `GET /actuator/health` on each service (ports 8080, 8081, 8082).

---

## Project structure

```
distributed-tracing-demo/
├── api-gateway/          # REST entry point, calls service-a, creates root span
│   ├── src/main/java/gateway/
│   │   ├── config/       # RestTemplate, OpenTelemetry Tracer bean
│   │   ├── controller/
│   │   └── services/
│   └── src/main/resources/
│       ├── application.yml
│       └── application-docker.yml
├── service-a/            # Receives from gateway, calls service-b, extracts/injects context
│   ├── src/main/java/serviceA/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── filter/       # TracingFilter (W3C extract, span creation)
│   │   └── services/
│   └── src/main/resources/
│       ├── application.yml
│       └── application-docker.yml
├── service-b/            # Leaf service, extracts context, creates span
│   ├── src/main/java/serviceB/
│   │   ├── config/
│   │   ├── controller/
│   │   └── filter/
│   └── src/main/resources/
├── docker-compose.yml    # Jaeger + api-gateway + service-a + service-b
├── Dockerfile.api-gateway
├── Dockerfile.service-a
├── Dockerfile.service-b
├── LICENSE
└── README.md
```

---

## License

This project is licensed under the [MIT License](LICENSE).
