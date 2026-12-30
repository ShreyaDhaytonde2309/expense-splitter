# Security review prompt

Run this at the end of every phase, against that phase's diff.

```
Act as an application security reviewer. Review the changes in this branch
against the OWASP Top 10:2025.

For each category from A01 to A10:
1. State whether it applies to this change.
2. List concrete findings with file and line.
3. Describe how the finding could be exploited.
4. Rate it Critical, High, Medium or Low.
5. Propose the smallest fix.

Also check for: secrets in code or history, missing authorization on object
access, unbounded input or pagination, sensitive data in logs or error
responses, unpinned dependencies or CI actions, and containers running as root.

Report only findings you can support from the code. Say what you did not check.
```
