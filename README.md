# Expense Splitter

REST API for sharing group expenses and settling balances with as few payments as possible.

## Stack

Java 25, Spring Boot 4, Spring Security, PostgreSQL, Flyway, Gradle, Docker, GitHub Actions

## Run

```bash
cp .env.example .env
```

Set `DB_PASSWORD` in `.env`, then:

```bash
docker compose up --build
```

Health check: http://localhost:8080/actuator/health

API docs (when `API_DOCS_ENABLED=true`): http://localhost:8080/swagger-ui.html

## Docs

- [Phases](docs/phases.md)
- [Architecture](docs/architecture.md)
- [Design decisions](docs/decisions.md)
- [OWASP checklist](docs/security/owasp-checklist.md)
- [Security review prompt](docs/security/owasp-review-prompt.md)
