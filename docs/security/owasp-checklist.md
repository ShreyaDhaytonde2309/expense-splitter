# OWASP Top 10:2025 checklist

| Category | Done | Still to do |
|---|---|---|
| A01 Broken Access Control | Deny by default, membership and owner checks on every group request | Checks for every new resource |
| A02 Security Misconfiguration | Only health exposed, API docs off by default, stack traces hidden, ports bound to localhost | Production profile (phase 8) |
| A03 Software Supply Chain Failures | Pinned CI actions, Dependabot, dependency review on pull requests | Dependency locking (phase 7) |
| A04 Cryptographic Failures | No secrets in the repository, BCrypt password hashing, signed tokens, refresh tokens stored as hashes | TLS (phase 8) |
| A05 Injection | Parameterised queries only, input validation on auth requests | Validation for new endpoints |
| A06 Insecure Design | Layered design, documented decisions | Threat model for money flows (phase 7) |
| A07 Authentication Failures | No default user, rate limiting, token expiry and rotation | Email verification, breached password check, cleanup of expired tokens (phase 7), real client IP behind a proxy (phase 8) |
| A08 Software or Data Integrity Failures | Versioned migrations, idempotent expense creation, optimistic locking | Idempotent creation checks |
| A09 Security Logging and Alerting Failures | Unhandled errors logged server side | Audit log and alerts (phase 7) |
| A10 Mishandling of Exceptional Conditions | Central handler returns generic errors | Failure and concurrency tests added |
