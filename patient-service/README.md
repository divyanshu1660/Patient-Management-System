# Patient Management System

A microservices-based patient management system built with **Java 17**, **Spring Boot**, **PostgreSQL**, **gRPC**, **Kafka**, and **Docker**.

## Architecture

```
┌─────────────┐     ┌──────────────┐     ┌──────────────┐
│  API Gateway │────▶│ Auth Service │────▶│  PostgreSQL  │
│   (8082)     │     │   (8081)     │     │   (5432)     │
└──────┬───────┘     └──────────────┘     └──────────────┘
       │
       │            ┌────────────────┐     ┌──────────────┐
       ├───────────▶│ Patient Service│────▶│  PostgreSQL  │
       │            │    (8080)      │     │   (5432)     │
       │            └───────┬────────┘
       │                    │ gRPC
       │            ┌───────▼────────┐
       │            │Billing Service │
       │            │    (9090)      │
       │            └────────────────┘
       │
       │            ┌──────────────────┐     ┌──────────┐
       └───────────▶│Analytics Service │◀────│  Kafka   │
                    │    (8083)        │     │ (29092)  │
                    └──────────────────┘     └──────────┘
```

## Services

| Service | Port | Description | Tech |
|---------|------|-------------|------|
| **api-gateway** | 8082 | REST API entry point, JWT validation, request routing | Spring Boot, Spring Security |
| **auth-service** | 8081 | User registration, login, JWT issuance | Spring Boot, Spring Security, OAuth2 JOSE |
| **patient-service** | 8080 | Patient CRUD, gRPC billing client, Kafka event producer | Spring Boot, JPA, gRPC, Kafka |
| **billing-service** | 9090 | Billing account management (gRPC) | Spring Boot, JPA, gRPC |
| **analytics-service** | 8083 | Kafka consumer, patient analytics metrics | Spring Boot, Kafka |

## Tech Stack

- **Java 17** — Language
- **Spring Boot 4.0** — Framework
- **PostgreSQL 17** — Primary database
- **H2** — In-memory database (billing-service)
- **gRPC** — Inter-service communication (patient ↔ billing)
- **Kafka** — Event streaming (patient → analytics)
- **JWT (HS256)** — Authentication
- **JUnit 5 + Mockito** — Testing
- **Docker + Docker Compose** — Containerization

## Quick Start

### Prerequisites
- Java 17+ (JDK)
- Docker (optional, for containerized run)

### Run Locally (without Docker)

```bash
# Start PostgreSQL and Kafka manually, then run each service:
./mvnw -f patient-service/pom.xml spring-boot:run
./mvnw -f auth-service/pom.xml spring-boot:run
./mvnw -f api-gateway/pom.xml spring-boot:run
./mvnw -f analytics-service/pom.xml spring-boot:run
# billing-service is gRPC-only, no web server
```

### Run with Docker

```bash
docker compose up --build
```

This starts all 8 containers: postgres, zookeeper, kafka, billing-service, patient-service, auth-service, analytics-service, api-gateway.

## API Endpoints

### Auth (`http://localhost:8082/auth`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| POST | `/auth/register` | Register new user | No |
| POST | `/auth/login` | Login, get JWT token | No |

### Patients (`http://localhost:8082/patients`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | `/patients` | List all patients | JWT |
| POST | `/patients` | Create patient | JWT |
| GET | `/patients/{id}` | Get patient by ID | JWT |
| PUT | `/patients/{id}` | Update patient | JWT |
| DELETE | `/patients/{id}` | Delete patient | JWT |

### Analytics (`http://localhost:8083/analytics`)

| Method | Path | Description | Auth |
|--------|------|-------------|------|
| GET | `/analytics/summary` | Get patient metrics | No |

## Example Usage

```bash
# Register
curl -X POST http://localhost:8082/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Admin","email":"admin@test.com","password":"password123"}'

# Login
curl -X POST http://localhost:8082/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@test.com","password":"password123"}'

# Create patient (use token from login)
curl -X POST http://localhost:8082/patients \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@test.com","age":30,"address":"New York"}'

# List patients
curl -H "Authorization: Bearer <TOKEN>" http://localhost:8082/patients

# Get analytics
curl http://localhost:8083/analytics/summary
```

## Key Features

- **Best-effort billing** — Patient creation succeeds even if billing service is down (returns `billingStatus: "FAILED"`)
- **gRPC inter-service communication** — Patient service creates billing accounts via gRPC
- **Kafka event streaming** — Patient created events are published to Kafka and consumed by analytics
- **JWT authentication** — All patient endpoints are protected via JWT tokens
- **Comprehensive error handling** — Validation errors, duplicate resources, not found, service unavailable

## Testing

```bash
# Run all tests
./mvnw test
./mvnw -f auth-service/pom.xml test
./mvnw -f api-gateway/pom.xml test
./mvnw -f billing-service/pom.xml test
```

**35 tests total** across all services.

## Deployment

See [DEPLOYMENT.md](DEPLOYMENT.md) for AWS EC2 deployment instructions.

```bash
# One-command deploy on Ubuntu EC2
sudo ./deploy.sh
```

## Project Structure

```
patient-service/
├── src/                    # patient-service (main)
├── auth-service/           # authentication service
├── api-gateway/            # API gateway
├── billing-service/        # gRPC billing service
├── analytics-service/      # Kafka analytics consumer
├── docker-compose.yml      # Docker orchestration
├── deploy.sh               # EC2 deployment script
└── DEPLOYMENT.md           # Deployment guide
```
