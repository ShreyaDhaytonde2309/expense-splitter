# OWASP Top 10:2025 checklist

| Category | Done in phase 1 | Still to do |
|---|---|---|
| A01 Broken Access Control | Deny by default | Per-group ownership checks (phase 3) |
| A02 Security Misconfiguration | Only health exposed, API docs off by default, stack traces hidden, ports bound to localhost | Production profile (phase 8) |
| A03 Software Supply Chain Failures | Pinned CI actions, Dependabot, dependency review on pull requests | Dependency locking (phase 7) |
| A04 Cryptographic Failures | No secrets in the repository | Password hashing, token signing (phase 2), TLS (phase 8) |
| A05 Injection | No handwritten SQL | Input validation on every request (phase 2 onward) |
| A06 Insecure Design | Layered design, documented decisions | Threat model for money flows (phase 4) |
| A07 Authentication Failures | No default user or generated password | Login, rate limiting, token expiry (phase 2) |
| A08 Software or Data Integrity Failures | Versioned migrations | Idempotent expense creation (phase 4) |
| A09 Security Logging and Alerting Failures | Unhandled errors logged server side | Audit log and alerts (phase 7) |
| A10 Mishandling of Exceptional Conditions | Central handler returns generic errors | Failure tests (phase 6) |
