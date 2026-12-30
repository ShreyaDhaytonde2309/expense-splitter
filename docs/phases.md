# Phases

Each phase has its own branch and pull request, squash merged into `main`.

| Phase | Branch | Scope | Status |
|---|---|---|---|
| 1. Foundation | `feature/phase-1-foundation` | Project setup, database, security baseline, error handling, Docker, CI | Done |
| 2. Authentication | `feature/phase-2-auth` | Register, login, BCrypt hashing, JWT, refresh tokens, login rate limiting | Done |
| 3. Groups | `feature/phase-3-groups` | Groups, members, roles, per-group authorization | Done |
| 4. Expenses | `feature/phase-4-expenses` | Equal, exact and percentage splits, transactions, idempotency, optimistic locking | Done |
| 5. Settlements | `feature/phase-5-settlements` | Balances, debt simplification algorithm, settlement records, pagination | Done |
| 6. Testing | `feature/phase-6-testing` | Unit tests, integration tests with Testcontainers, coverage | Done |
| 7. Hardening | `feature/phase-7-hardening` | Audit logging, metrics, full OWASP review | Done |
| 8. Release | `feature/phase-8-release` | Release image, production profile, demo script, final documentation | Done |
