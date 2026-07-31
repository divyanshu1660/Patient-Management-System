# AWS EC2 Deployment Guide

## 1. Provision EC2 Instance
- **AMI**: Ubuntu Server 22.04 LTS
- **Instance Type**: t3.medium (2 vCPU, 4GB RAM)
- **Security Groups**:
  - SSH (22) — your IP
  - HTTP (80) — 0.0.0.0/0 (optional, for nginx)
  - HTTPS (443) — 0.0.0.0/0 (optional, for nginx)
  - Custom TCP: 8080-8083, 9090, 5432, 9092, 2181 — 0.0.0.0/0

## 2. Connect & Deploy
```bash
ssh -i your-key.pem ubuntu@your-ec2-ip

# Install Git
sudo apt-get update && sudo apt-get install -y git

# Clone project
git clone <your-repo-url> /opt/patient-management
cd /opt/patient-management

# Run deployment script
chmod +x deploy.sh
sudo ./deploy.sh
```

## 3. Environment Variables
All env vars are pre-configured in `docker-compose.yml`. Key defaults:
- `DB_URL=jdbc:postgresql://postgres:5432/patient_db`
- `KAFKA_BOOTSTRAP_SERVERS=kafka:9092`
- `JWT_SECRET=bXktcGF0aWVudC1tYW5hZ2VtZW50LXNlY3JldC1rZXktMzItYnl0ZXMhIQ==`
- `BILLING_SERVICE_HOST=billing-service`
- `BILLING_SERVICE_PORT=9090`

## 4. Verify Deployment
```bash
# Check all containers
docker compose ps

# Test auth
curl -X POST http://localhost:8082/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Admin","email":"admin@test.com","password":"password123"}'

# Test patient creation (use token from auth response)
curl -X POST http://localhost:8082/patients \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Content-Type: application/json" \
  -d '{"name":"John Doe","email":"john@test.com","age":30,"address":"NYC"}'

# Check analytics
curl http://localhost:8083/analytics/summary
```

## 5. Services & Ports
| Service | Port | Description |
|---------|------|-------------|
| api-gateway | 8082 | REST API entry point |
| patient-service | 8080 | Patient CRUD + gRPC client |
| billing-service | 9090 | gRPC billing service |
| auth-service | 8081 | JWT auth |
| analytics-service | 8083 | Kafka analytics |
| postgres | 5432 | Database |
| kafka | 29092 | Event streaming |
| zookeeper | 2181 | Kafka coordination |
