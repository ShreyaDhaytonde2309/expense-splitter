# Expense Splitter

REST API for sharing group expenses and settling balances with as few payments as possible.

## Stack

Java 25, Spring Boot 4, Spring Security, PostgreSQL, Flyway, Gradle, Docker, GitHub Actions

## Run

```bash
cp .env.example .env
```

Set `DB_ADMIN_PASSWORD`, `DB_PASSWORD` and `JWT_SECRET` (at least 32 bytes, for example from `openssl rand -base64 48`) in `.env`, then:

```bash
docker compose up --build
```

Health check: http://localhost:8081/actuator/health

Metrics: http://localhost:8081/actuator/prometheus

API docs (when `API_DOCS_ENABLED=true`): http://localhost:8080/swagger-ui.html

## Test

Docker must be running. Requires Gradle 9.5 and JDK 25.

```bash
gradle check
```

Coverage report: `build/reports/jacoco/test/html/index.html`

## API

| Method | Path | Auth |
|---|---|---|
| POST | `/api/v1/auth/register` | No |
| POST | `/api/v1/auth/login` | No |
| POST | `/api/v1/auth/refresh` | Refresh token |
| POST | `/api/v1/auth/logout` | Refresh token |
| GET | `/api/v1/users/me` | Access token |
| POST, GET | `/api/v1/groups` | Access token |
| GET | `/api/v1/groups/{groupId}` | Member |
| POST | `/api/v1/groups/{groupId}/members` | Owner |
| DELETE | `/api/v1/groups/{groupId}/members/{userId}` | Owner or self |
| POST, GET | `/api/v1/groups/{groupId}/expenses` | Member |
| GET | `/api/v1/groups/{groupId}/expenses/{expenseId}` | Member |
| PUT, DELETE | `/api/v1/groups/{groupId}/expenses/{expenseId}` | Creator or owner |
| GET | `/api/v1/groups/{groupId}/balances` | Member |
| GET | `/api/v1/groups/{groupId}/settlement-plan` | Member |
| GET | `/api/v1/groups/{groupId}/settlements` | Member |
| POST | `/api/v1/groups/{groupId}/settlements` | Payer or payee |
| DELETE | `/api/v1/groups/{groupId}/settlements/{settlementId}` | Payee |

## Docs

- [Phases](docs/phases.md)
- [Architecture](docs/architecture.md)
- [Design decisions](docs/decisions.md)
- [OWASP checklist](docs/security/owasp-checklist.md)
- [Security review prompt](docs/security/owasp-review-prompt.md)
- [Threat model](docs/security/threat-model.md)
