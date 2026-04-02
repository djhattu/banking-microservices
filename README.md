# 🏦 Banking Microservices System

## 🚀 Overview
A real-time **event-driven banking system** built using:

- Spring Boot (Microservices)
- Apache Kafka (Event Streaming)
- PostgreSQL (Data Persistence)
- Docker (Containerization)

This project demonstrates **enterprise-grade architecture patterns** such as:

- Event-driven communication
- Idempotent processing
- Outbox pattern (reliable messaging)
- JWT-based security

---

## 🔧 Features

- Account creation & balance management  
- Money transfer using **Kafka event-driven flow**  
- Idempotent transaction processing (no duplicate updates)  
- Kafka producer & consumer integration  
- Retry mechanism + Dead Letter Queue (DLQ) handling  
- Secure APIs using **JWT authentication**  
- Email notifications for transfer events
- Application logging with file output
- Retry support for mail delivery failures

---

# 🔐 Security – JWT Authentication

This application uses **Spring Security with JWT (JSON Web Token)** for stateless authentication.

## 🔄 Authentication Flow

```text
1. User sends login request
   POST /api/auth/login
   { username, password }

2. Spring Security validates credentials
   - AuthenticationManager
   - UserDetailsService
   - BCryptPasswordEncoder

3. On success → JWT token generated

4. Token returned to client
   { "token": "eyJhbGciOiJIUzI1NiJ9..." }

5. Client sends token in every request
   Authorization: Bearer <token>

6. JwtAuthenticationFilter validates token

7. SecurityContext is populated

8. Access granted to protected APIs
```

---

## 🔒 Secured Endpoints

| Endpoint | Access |
|----------|--------|
| `/api/auth/**` | Public |
| `/actuator/health` | Public |
| `/api/accounts/**` | Authenticated |
| `/api/transfers/**` | Authenticated |

---

## 🏗️ Architecture

- **Auth Module** – login, JWT token generation, role-based access
- **Account Service** → manages accounts & balances  
- **Transfer Service** → publishes transfer events to Kafka  
- **Kafka Producer/Consumer** – publish and consume transfer events
- **Consumer Service** → processes events with idempotency
- **Mail Service** – send notifications on successful transfers
- **Audit & Logging** – capture application flow and errors  

---

## 🔁 Event Flow

```text
1. User initiates transfer
2. Transfer Service publishes event to Kafka
3. Event stored in Outbox table (reliability)
4. Kafka delivers event to consumer
5. Consumer performs idempotency check
6. Account balances updated
7. Offset committed
```

---

## ⚡ Event-Driven Design Benefits

- Loose coupling between services  
- High scalability  
- Fault tolerance with retries & DLQ  
- Supports high-volume transaction processing  

---

## 🧾 Idempotency Handling

To prevent duplicate processing:

- Each event has a unique `eventId`
- Processed events are stored in DB
- Duplicate events are ignored safely

---

## 📊 Monitoring (Spring Boot Actuator)

Actuator endpoints provide:

- `/actuator/health` → service health check  
- `/actuator/metrics` → performance metrics  
- `/actuator/mappings` → API mappings  

---

## ⚙️ Tech Stack

- Java 17  
- Spring Boot 3.x  
- Spring Security (JWT)  
- Spring Data JPA
- Apache Kafka  
- PostgreSQL  
- Docker  
- Maven 
- Flyway
- Mailpit / SMTP
- Spring Retry
- SLF4J / Logback 


The application uses **SLF4J with Logback** for logging.

### Logging features
- Logs written to console and file
- Centralized application log file
- Request / response logging support
- Error logging with stack traces
- Sensitive values such as account numbers, email, and phone can be masked before logging

### Log file configuration

In `application.properties`:

```properties
logging.file.name=logs/app.log
logging.level.root=INFO
logging.level.com.vision.bank=DEBUG

---

## ▶️ How to Run

### 1. Start Kafka (Docker)

```bash
docker-compose up -d
```

### 2. Start PostgreSQL

Ensure DB is running and configured:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/bankingdb
```

### 3. Run Application

```bash
mvn spring-boot:run
```

---

## 🔑 Test Authentication

### Login

```http
POST /api/auth/login
```

```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Use Token

```http
Authorization: Bearer <jwt-token>
```

---

## 🏗️ Architecture Highlights

- Stateless authentication using JWT  
- Event-driven microservices using Kafka  
- Reliable messaging using Outbox Pattern  
- Idempotent consumers for safe processing  
- Scalable and fault-tolerant design  

---

## 🧠 Future Enhancements

- Refresh tokens & session management  
- Role-based access control (RBAC)  
- API Gateway (Spring Cloud Gateway)  
- Circuit breaker (Resilience4j)  
- Distributed tracing (Zipkin)  
- Monitoring with Prometheus + Grafana  

---

## 👨‍💻 Author

**Davinder Jhattu**  
Enterprise Software Architect | Full Stack Developer  
25+ years of experience building scalable enterprise systems  

---

## ⭐ Why this project matters

This project demonstrates:

- Real-world banking architecture  
- Enterprise security implementation  
- Distributed system design  
- Hands-on microservices & Kafka experience  

