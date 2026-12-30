# Deployment

## Image

Pushing a tag such as `v1.0.0` builds the image and publishes it to `ghcr.io/shreyadhaytonde2309/expense-splitter`.

## Configuration

| Variable | Required | Meaning |
|---|---|---|
| `DB_URL` | Yes | JDBC URL of PostgreSQL |
| `DB_USERNAME` | Yes | Non-superuser database role |
| `DB_PASSWORD` | Yes | Password of that role |
| `JWT_SECRET` | Yes | At least 32 random bytes |
| `SPRING_PROFILES_ACTIVE` | Recommended | Set to `prod` |
| `MANAGEMENT_PORT` | No | Health and metrics, default 8081 |

## Checklist

- Terminate TLS in a reverse proxy or load balancer in front of port 8080.
- The `prod` profile trusts forwarded headers, so only the proxy may reach port 8080.
- Keep the management port private.
- Run a single instance, or move rate limiting to a shared store first.
