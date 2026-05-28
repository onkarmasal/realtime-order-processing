# 🚀 Realtime Order Processing System

> Event-driven microservice for real-time order processing using Spring Boot 3, Apache Kafka, PostgreSQL, and Redis

## 📋 Project Overview
This system processes orders in real-time using event-driven architecture. When an order is placed, it's saved to the database and published to Kafka for asynchronous processing.

## 🛠️ Tech Stack

| Component | Technology |
|-----------|-----------|
| **Backend** | Spring Boot 3.2, Java 17 |
| **Database** | PostgreSQL 15 |
| **Cache** | Redis 7 |
| **Messaging** | Apache Kafka 3.6 |
| **Monitoring** | Prometheus + Grafana |
| **Container** | Docker + Docker Compose |
| **CI/CD** | GitHub Actions |

## 🏗️ Architecture

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose

### Local Development
```bash
# 1. Clone repository
git clone https://github.com/onkarmasal/realtime-order-processing.git
cd realtime-order-processing

# 2. Start infrastructure (PostgreSQL, Kafka, Redis)
cd docker
docker-compose up -d

# 3. Run application
mvn spring-boot:run

# 4. Access API
http://localhost:8080/api/orders

# Build and run
docker build -t realtime-order-service .
docker run -p 8080:8080 realtime-order-service
