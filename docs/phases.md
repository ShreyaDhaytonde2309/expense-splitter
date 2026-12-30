# Phases

Each phase has its own branch and pull request, squash merged into `main`.

| Phase | Branch | Scope | Status |
|---|---|---|---|
| 1. Foundation | `feature/phase-1-foundation` | Project setup, database, security baseline, error handling, Docker, CI | In review |
| 2. Authentication | `feature/phase-2-auth` | Register, login, BCrypt hashing, JWT, refresh tokens, login rate limiting | Planned |
| 3. Groups | `feature/phase-3-groups` | Groups, members, roles, per-group authorization | Planned |
| 4. Expenses | `feature/phase-4-expenses` | Equal, exact and percentage splits, transactions, idempotency, optimistic locking | Planned |
| 5. Settlements | `feature/phase-5-settlements` | Balances, debt simplification algorithm, settlement records, pagination | Planned |
| 6. Testing | `feature/phase-6-testing` | Unit tests, integration tests with Testcontainers, coverage | Planned |
| 7. Hardening | `feature/phase-7-hardening` | Audit logging, metrics, full OWASP review | Planned |
| 8. Release | `feature/phase-8-release` | Deployment, demo data, final documentation | Planned |
