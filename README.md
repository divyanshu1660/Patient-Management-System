Patient Management System | Java 17, Spring Boot, Kafka, gRPC, PostgreSQL, Docker, JUnit/Mockito– Architected microservices backend with 5 services (Patient, Billing, Auth, Analytics, API Gateway) using Spring
Boot with layered architecture; containerized and deployed on AWS EC2 via Docker.– Built JWT-based auth service with Spring Security (RBAC) and Spring Cloud Gateway as single ingress
for routing, token validation, and request filtering across all services.– Implemented async event-driven Analytics service consuming Apache Kafka topics with Protobuf-serialized
messages for high-throughput, decoupled inter-service communication.– Developed gRPC-based Billing service using Protocol Buffers, enabling strongly typed, low-latency RPC calls
from Patient service
