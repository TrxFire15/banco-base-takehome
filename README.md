# banco-base-takehome

Banco Base take-home project.

## Objective

| Requirement | Implementation |
|-------------|----------------|
| Create payment (concept, quantity, payer, payee, amount, status) | `POST /api/payments` |
| Verify payment status | `GET /api/payments/{id}/status` |
| Change payment status | `PATCH /api/payments/{id}/status` |
| Notify RabbitMQ on status change |

## Tech Stack

| Layer | Technology |
|-------|------------|
| Backend | Java 17, Spring Boot 3.2.5, Lombok, JUnit |
| Database | MongoDB 6.0 |
| Messaging | RabbitMQ 3.12 |
| Security | JWT (Spring Security) |
| Frontend | Next.js 16, React 19, TypeScript, Shadcn/UI |
| Infrastructure | Docker, Docker Compose |

## Quick Start

```bash
open -a Docker          # Start Docker Desktop
docker compose up --build
```

| Service | URL |
|---------|-----|
| Frontend | http://localhost:3000 (admin/admin123)|
| API | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui.html |
| Health | http://localhost:8080/actuator/health |
| RabbitMQ UI | http://localhost:15672 (guest / guest) |

Login credentials: `admin` / `admin123`

```bash
make up       # foreground
make upd      # background
make logs     # follow logs
make down     # stop
make clean    # stop and remove volumes
```

## Project Structure

```
backend/          Spring Boot API (package: banco.base.test)
frontend/         Next.js client
docs/
  schemas/        MongoDB JSON schemas
  postman/        Postman collection
  rabbitmq-messaging.json
docker-compose.yml
```

## Architecture

Hexagonal architecture (ports and adapters) under `banco.base.test`:

```
domain/           Aggregates, value objects, domain events, status strategies
application/      Use cases (ports in), application services
infrastructure/   REST controllers, MongoDB adapters, RabbitMQ adapters
shared/           DTOs, mappers, API responses
```

Design patterns in use:

- **Strategy** — valid status transitions per `PaymentStatus`
- **Repository** — persistence abstraction via ports
- **Domain Events** — `PaymentStatusChangedEvent` published to RabbitMQ
- **Template Method** — `BasePaymentEventConsumer` with idempotent handling
- **Optimistic Locking** — `@Version` on payment documents

## API

All payment endpoints require a JWT obtained from login.

### Authentication

```
POST /api/auth/login
Content-Type: application/json

{ "username": "admin", "password": "admin123" }

→ { "token": "<jwt>", "expiresIn": 3600000 }
```

Use header: `Authorization: Bearer <token>`

### Payments

| Method | Path | Description |
|--------|------|-------------|
| POST | `/api/payments` | Create payment |
| GET | `/api/payments/{id}` | Get payment |
| GET | `/api/payments/{id}/status` | Get status only |
| PATCH | `/api/payments/{id}/status` | Update status |
| GET | `/api/payments?page=0&size=20&status=PENDING` | List (paginated, optional filter) |

**Create payment**

```json
{
  "concept": "Hardware purchase",
  "productQuantity": 2,
  "payer": "John Doe",
  "payee": "Tech Store",
  "totalAmount": 1500.00
}
```

**Update status**

```json
{ "status": "PROCESSING" }
```

**Payment statuses**

| Status | Allowed transitions |
|--------|---------------------|
| PENDING | PROCESSING, CANCELLED |
| PROCESSING | COMPLETED, FAILED |
| COMPLETED | — (terminal) |
| FAILED | PENDING |
| CANCELLED | — (terminal) |

Concurrent updates return HTTP 409 when optimistic locking detects a conflict.

## RabbitMQ

When a payment status changes, the backend publishes a `PaymentStatusChangedEvent` to a topic exchange. Two consumers process the same event independently:

```
banco-base-takehome-backend
        │
        ▼
banco-base-takehome.payment.events  (topic exchange)
        │
        ├──► banco-base-takehome.payment.notification.queue  → PaymentNotificationConsumer
        └──► banco-base-takehome.payment.audit.queue           → PaymentAuditConsumer
```

Full specification: [`docs/rabbitmq-messaging.json`](docs/rabbitmq-messaging.json)

Consumers are idempotent — processed events are tracked in the `processed_events` MongoDB collection by `eventId` and consumer name.

## Database

MongoDB database: `banco_base_takehome`

| Collection | Purpose |
|------------|---------|
| `payments` | Payment records |
| `users` | Authentication |
| `processed_events` | Idempotency tracking for RabbitMQ consumers |

Payment schema: [`docs/schemas/payment.schema.json`](docs/schemas/payment.schema.json)

## Deliverables

| Deliverable | Location |
|-------------|----------|
| Java source code | `backend/src/main/java/banco/base/test/` |
| Database schema (JSON) | `docs/schemas/payment.schema.json`, `docs/schemas/processed_events.schema.json` |
| Docker files | `backend/Dockerfile`, `frontend/Dockerfile`, `docker-compose.yml` |
| Postman collection | `docs/postman/banco-base-takehome-postman.postman_collection.json` |
| RabbitMQ definition | `docs/rabbitmq-messaging.json` |

## Testing

```bash
# Backend unit tests (requires Maven)
cd backend && mvn test

# Frontend unit tests
cd frontend && npm test

# Frontend local dev
cd frontend && cp .env.example .env.local && npm install && npm run dev
```

Copy `.env.example` to configure local overrides.

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `MONGODB_URI` | `mongodb://localhost:27017/banco_base_takehome` | MongoDB connection |
| `RABBITMQ_HOST` | `localhost` | RabbitMQ host |
| `JWT_SECRET` | (dev default in compose) | JWT signing key |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:3000` | Allowed frontend origin |
| `NEXT_PUBLIC_API_URL` | `http://localhost:8080` | Frontend API base URL |

## Services (Docker Compose)

| Container | Image / Build | Port |
|-----------|---------------|------|
| banco-base-takehome-mongodb | mongo:6.0 | 27017 |
| banco-base-takehome-rabbitmq | rabbitmq:3.12-management-alpine | 5672, 15672 |
| banco-base-takehome-backend | backend/Dockerfile | 8080 |
| banco-base-takehome-frontend | frontend/Dockerfile | 3000 |

All services include health checks and `restart: unless-stopped`.