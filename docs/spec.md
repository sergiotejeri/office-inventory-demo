# Specification and acceptance

Independent personal demonstration.

1. Create, increase, decrease and read fictitious office supply stock.
2. Reject negative quantities, duplicate items, missing items and operations exceeding stock.
3. Persist data through a JDBC repository and Flyway migration.
4. Explicitly publish current stock as JSON to Kafka; no transactional outbox or exactly-once claim.
5. Quality gate: at least 90% line and branch coverage, 64 tests currently passing.
6. Real local integration: 12 -> 17 -> 14 stored in PostgreSQL and event consumed independently.
7. Demo only, loopback ports, single-instance synchronization. No production, employer code or real personal data.

Evidence: docs/e2e-evidence.json and local JaCoCo report. CI workflow prepared, remote run pending.

