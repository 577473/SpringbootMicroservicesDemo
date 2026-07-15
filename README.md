# MicroServicesDemo

A modern **Spring Cloud** microservices demo project built with Java 25, demonstrating cloud-native patterns including service discovery, API gateway, centralized configuration, inter-service communication with circuit breaking, and database-per-service persistence.

---

## Architecture Overview

```
Client / External
     │
     ▼
API Gateway (8080) ─── Spring Cloud Gateway (WebFlux)
     │
     ├── lb://product-service ──► product-service (8081) ──► MySQL (product_db)
     │                                    ▲
     │                                    │ OpenFeign (via Eureka)
     │                                    │
     └── lb://order-service ──► order-service (8082) ──► MySQL (order_db)
                                      │
                               [Resilience4j Circuit Breaker]
```

All services register with **Eureka** (discovery-server, port 8761) and pull configuration from **Spring Cloud Config Server** (port 8888), which is backed by a remote Git repository.

---

## Services

### Infrastructure

| Service | Port | Description |
|---------|------|-------------|
| **config-server** | 8888 | Centralized config server backed by Git (`ms-config-repo`) |
| **discovery-server** | 8761 | Netflix Eureka service registry |
| **api-gateway** | 8080 | Spring Cloud Gateway (reactive), routes requests via service discovery |

### Business

| Service | Port | Database | Description |
|---------|------|----------|-------------|
| **product-service** | 8081 | `product_db` (MySQL) | Product CRUD (`/api/products`) |
| **order-service** | 8082 | `order_db` (MySQL) | Order creation (`/api/orders`) with Feign call to product-service |

---

## Technology Stack

| Category | Technology | Version |
|----------|-----------|---------|
| **Language** | Java | 25 |
| **Framework** | Spring Boot | 4.1.0 |
| **Cloud** | Spring Cloud | 2025.1.2 |
| **Build** | Apache Maven | Multi-module |
| **Service Discovery** | Netflix Eureka | Server + Client 5.0.2 |
| **API Gateway** | Spring Cloud Gateway | 5.0.2 (WebFlux) |
| **Config Management** | Spring Cloud Config | Git-backed |
| **Persistence** | Spring Data JPA / Hibernate | — |
| **Database** | MySQL (mysql-connector-j) | — |
| **Inter-service Calls** | OpenFeign | — |
| **Circuit Breaker** | Resilience4j | spring-boot3 |
| **Monitoring** | Spring Boot Actuator | — |
| **Code Generation** | Lombok | 1.18.46 |

---

## API Endpoints

### product-service (`/api/products`)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/products` | Create a product |
| `GET` | `/api/products` | List all products |
| `GET` | `/api/products/{id}` | Get product by ID |

### order-service (`/api/orders`)

| Method | Path | Parameters | Description |
|--------|------|-----------|-------------|
| `POST` | `/api/orders` | `productId`, `quantity` | Create an order (falls back to "FAILED" status if product-service is unavailable) |

---

## Database Models

### product-service — `products`

| Column | Type | Notes |
|--------|------|-------|
| `id` | `Long` | PK, auto-increment |
| `name` | `String` | NOT NULL |
| `price` | `Double` | NOT NULL |
| `available_quantity` | `Integer` | nullable |

### order-service — `orders`

| Column | Type | Notes |
|--------|------|-------|
| `id` | `Long` | PK, auto-increment |
| `product_id` | `Long` | Reference to product (logical FK) |
| `quantity` | `Integer` | nullable |
| `total_price` | `Double` | nullable |
| `status` | `String` | `"CREATED"` or `"FAILED"` |

---

## Architectural Patterns

- **API Gateway** — single entry point via Spring Cloud Gateway with load-balanced service discovery
- **Service Discovery** — Eureka for dynamic service registration and lookup
- **Centralized Configuration** — Config Server pulls from Git; all services bootstrap from it
- **Circuit Breaker** — Resilience4j protects order-service's Feign call to product-service
- **Database per Service** — each service owns its own MySQL database
- **Inter-service Communication** — synchronous REST via OpenFeign

---

## Getting Started

### Prerequisites

- JDK 25
- Apache Maven
- MySQL (local instances: `product_db`, `order_db`)

### Run

```bash
# Start infrastructure services (order matters)
mvn spring-boot:run -pl config-server
mvn spring-boot:run -pl discovery-server
mvn spring-boot:run -pl api-gateway

# Start business services
mvn spring-boot:run -pl product-service
mvn spring-boot:run -pl order-service
```

The API gateway is available at `http://localhost:8080`.

---

## Notes

- No security / authentication is implemented
- No Docker or Kubernetes configuration is included
- No tests are currently written
- Credentials in config files are plaintext (demo only)
