# Architecture

A single Spring Boot service backed by PostgreSQL.

```
client -> security filter chain -> controller -> service -> repository -> PostgreSQL
```

## Packages

| Package | Responsibility |
|---|---|
| `config` | Security and API documentation setup |
| `common` | Shared error handling |
| `auth` | Registration, login, tokens, rate limiting |
| `user` | User accounts and profile |
| `group` | Groups, membership, access checks |
| `expense` | Expenses and split calculation |
| `settlement` | Balances, debt simplification, recorded payments |

## Rules

- Controllers handle HTTP only. Business logic lives in services.
- Request and response objects are separate from database entities.
- The database schema changes only through Flyway migrations.
- Errors are returned as RFC 9457 problem details.
