# Threat model

| Threat | Control | Remaining risk |
|---|---|---|
| Password guessing | BCrypt, per-account and per-client rate limits | Limits are per instance |
| Stolen refresh token | Single use, reuse revokes all sessions, stored hashed | Usable until the owner next refreshes |
| Stolen access token | 15 minute lifetime | No early revocation |
| Reading another group's data | Membership check on every group request, 404 to outsiders | New endpoints must call the check |
| Faked repayment | Only payer or payee can record it, capped at the amount owed | The other party does not confirm it |
| Duplicate money records | Idempotency keys and unique constraints | None known |
| Concurrent changes corrupting balances | Row lock per group, optimistic version on edits | Lock contention in very large groups |
| Account enumeration | Identical login errors | Registration and add member reveal registered emails |
| Resource exhaustion | Paging limits, list size limits, request size limit | Chunked bodies are bounded only by the JSON parser |
| Member adds someone and charges them without consent | Only group members can create expenses, the owner controls membership | Accepted: the app trusts members of a group, there is no invite or dispute step |
| Debtor records a payment that never happened | The payee can reverse it | The payee has to notice |
