# Patient Management System

A cloud-ready **microservices-based Patient Management System** built using **Java 17** and **Spring Boot**. The application demonstrates modern backend engineering practices including **JWT authentication**, **API Gateway**, **Apache Kafka event streaming**, **gRPC communication**, **PostgreSQL persistence**, **Docker containerization**, and deployment on **AWS EC2**.

---

## 🚀 Features

* Microservices architecture with independent, loosely coupled services
* JWT-based authentication and role-based access control (RBAC)
* Centralized API Gateway for routing and request filtering
* Event-driven communication using Apache Kafka
* High-performance synchronous communication using gRPC
* PostgreSQL database for persistent storage
* Dockerized services for easy deployment
* Unit and integration testing with JUnit and Mockito

---

## 🏗️ Architecture

The system consists of the following microservices:

### 1. Patient Service

* Manages patient records and CRUD operations
* Stores patient information in PostgreSQL
* Publishes patient-related events to Kafka
* Invokes the Billing Service through gRPC

### 2. Billing Service

* Exposes gRPC APIs
* Generates billing information for patients
* Uses Protocol Buffers for strongly typed communication
* Optimized for low-latency RPC calls

### 3. Authentication Service

* User registration and login
* JWT token generation and validation
* Spring Security-based Role-Based Access Control (RBAC)

### 4. Analytics Service

* Kafka consumer
* Processes patient events asynchronously
* Uses Protocol Buffers serialized messages
* Demonstrates event-driven architecture for scalable analytics

### 5. API Gateway

* Single entry point for all client requests
* Routes requests to appropriate microservices
* Validates JWT tokens
* Applies request filtering and security policies

---

## 🛠️ Tech Stack

| Category         | Technologies           |
| ---------------- | ---------------------- |
| Language         | Java 17                |
| Framework        | Spring Boot            |
| Security         | Spring Security, JWT   |
| Gateway          | Spring Cloud Gateway   |
| Database         | PostgreSQL             |
| Messaging        | Apache Kafka           |
| RPC              | gRPC, Protocol Buffers |
| Build Tool       | Maven                  |
| Testing          | JUnit 5, Mockito       |
| Containerization | Docker                 |
| Deployment       | AWS EC2                |

---

## 📦 Microservice Communication

### Synchronous Communication

* Patient Service → Billing Service
* Implemented using **gRPC**
* Protocol Buffers used for request/response serialization

### Asynchronous Communication

* Patient Service publishes events to Kafka
* Analytics Service consumes Kafka events
* Enables loose coupling and scalable event processing

---

## 🔐 Authentication Flow

1. User logs in via the Authentication Service.
2. A JWT access token is generated.
3. Client includes the token in subsequent requests.
4. API Gateway validates the token.
5. Valid requests are forwarded to downstream services.
6. Spring Security enforces role-based authorization.

---

## 📂 Project Structure

```text
patient-management-system/
│
├── api-gateway/
├── auth-service/
├── patient-service/
├── billing-service/
├── analytics-service/
├── protobuf/
├── docker-compose.yml
└── README.md
```

---

## ▶️ Running the Project

### Prerequisites

* Java 17
* Maven
* Docker
* PostgreSQL
* Apache Kafka
* Docker Compose

### Clone the Repository

```bash
git clone https://github.com/your-username/patient-management-system.git
cd patient-management-system
```

### Build the Services

```bash
mvn clean install
```

### Start the Application

```bash
docker compose up --build
```

The application will start all microservices along with the required infrastructure.

---

## 🧪 Testing

Run unit tests using:

```bash
mvn test
```

The project includes:

* JUnit 5 test cases
* Mockito-based unit tests
* Service layer testing
* Controller testing

---

## 📈 Highlights

* Designed a production-style microservices architecture.
* Implemented secure JWT authentication with Spring Security.
* Built a centralized API Gateway for routing and authentication.
* Developed gRPC-based inter-service communication for low latency.
* Implemented asynchronous event processing using Apache Kafka.
* Dockerized all services for consistent deployments.
* Deployed the application on AWS EC2.

---

## 🔮 Future Enhancements

* Kubernetes deployment
* Distributed tracing with Zipkin
* Centralized logging using ELK Stack
* Prometheus and Grafana monitoring
* Circuit Breaker using Resilience4j
* CI/CD pipeline with GitHub Actions
* Redis caching
* OpenAPI/Swagger documentation

---

## 👨‍💻 Author

**Divyanshu Aseri**

Backend Developer | Java | Spring Boot | Microservices | Kafka | gRPC | PostgreSQL | Docker | AWS
