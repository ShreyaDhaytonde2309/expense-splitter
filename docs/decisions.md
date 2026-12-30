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

## Short-lived JWT plus rotating refresh token

Access tokens are stateless and expire after 15 minutes. Refresh tokens are random values stored only as SHA-256 hashes and can be used once. Reusing one revokes every refresh token of that user, because it suggests theft. An access token already issued stays valid until it expires.

## HS256 signing

One service both signs and verifies, so a shared secret is enough. RS256 would be needed if other services had to verify tokens.

## BCrypt with cost 12

Deliberately slow to resist offline guessing. BCrypt reads only 72 bytes, so longer passwords are rejected instead of silently truncated.

## Login does not reveal whether an account exists

The same message is returned for an unknown email and a wrong password, and a placeholder hash is checked so response times are similar. Registration does report a taken email; hiding that needs email verification.

## In-memory rate limiting

Enough for one instance. Several instances would need a shared store such as Redis. The per-account limit lets someone delay another user's login for a minute, which is accepted in exchange for slowing password guessing.

## Non-members get 404, not 403

A 403 would confirm that a group exists. Members who lack the owner role get 403 because they already know the group.

## Row lock per group

Every change inside a group first locks the group row. Membership, expenses and settlements of one group are then serialised, which removes races such as adding an expense for a member who is being removed. Different groups do not block each other.

## Money as integers in minor units

Amounts are `long` values of the smallest currency unit. Floating point cannot represent decimal fractions exactly. Leftover units from a division are handed out one at a time, so shares always add up to the total.

## Idempotency key on creation

A client that retries after a timeout sends the same key and gets the original expense back instead of creating a duplicate. A different body with the same key is rejected.

## Optimistic locking for edits

The client sends the version it read. If the expense changed since, the update is rejected with 409 instead of silently overwriting.

## Soft delete

Deleted expenses stay in the table so money history remains auditable.

## Balances are calculated, not stored

A balance is amount paid minus own share, plus payments sent, minus payments received. Deriving it from the records means it can never drift. A stored balance table would be the next step if groups became very large.

## Greedy debt simplification

The largest debtor repeatedly pays the largest creditor, using two priority queues. It runs in O(n log n) and needs at most n - 1 payments. Finding the true minimum number of payments is NP-hard, so this is a deliberate approximation.
