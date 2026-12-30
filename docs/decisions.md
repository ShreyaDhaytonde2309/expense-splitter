# Design decisions

## A monolith, not microservices

The domain is small and balance updates need one database transaction. Splitting it would add network failures and distributed transactions with no benefit.

## PostgreSQL

Money data is relational and needs constraints and ACID transactions.

## Flyway with `ddl-auto: validate`

Schema changes are versioned, reviewable and repeatable. Hibernate only checks that entities match the schema and never changes it.

## Deny by default

Every endpoint requires authentication unless it is explicitly listed as public. A forgotten rule fails closed.

## CSRF protection disabled

The API is stateless and will authenticate with a token in the `Authorization` header. Browsers do not attach that header automatically, so cross-site request forgery does not apply. This must be revisited if cookies are ever used.

## API documentation off by default

Swagger UI describes the whole attack surface, so it is enabled only where `API_DOCS_ENABLED=true`.

## No Gradle wrapper

The Gradle version is pinned in the Dockerfile and the CI workflow. The generated wrapper scripts are left out to keep vendored code out of the repository.
