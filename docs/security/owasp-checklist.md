# OWASP Top 10:2025 checklist

| Category | Done | Still to do |
|---|---|---|
| A01 Broken Access Control | Deny by default, membership and owner checks on every group request | Checks for every new resource |
| A02 Security Misconfiguration | Only health exposed, API docs off by default, stack traces hidden, ports bound to localhost, management endpoints on a separate port, request size limit | Production profile (phase 8) |
| A03 Software Supply Chain Failures | Pinned CI actions, Dependabot, dependency review on pull requests, base images pinned by digest, CodeQL | Dependency locking |
| A04 Cryptographic Failures | No secrets in the repository, BCrypt password hashing, signed tokens, refresh tokens stored as hashes | TLS (phase 8) |
| A05 Injection | Parameterised queries only, input validation on auth requests | Validation for new endpoints |
| A06 Insecure Design | Layered design, documented decisions | Threat model review when features change |
| A07 Authentication Failures | No default user, rate limiting, token expiry and rotation | Email verification, breached password check, real client IP behind a proxy (phase 8) |
| A08 Software or Data Integrity Failures | Versioned migrations, idempotent expense creation, optimistic locking | Idempotent creation checks |
| A09 Security Logging and Alerting Failures | Unhandled errors logged, audit events with request ids and counters | Alerting rules on the audit metrics |
| A10 Mishandling of Exceptional Conditions | Central handler returns generic errors | Failure and concurrency tests added |
