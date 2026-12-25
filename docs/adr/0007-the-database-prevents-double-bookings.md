# 7. The database prevents double bookings

- Status: accepted
- Date: 2026-12-25

## Context

The backend looked for overlapping appointments and then saved the new one. Between these two steps, someone else could book the same time. In a test, eight of eight parallel bookings were accepted ([#10](https://github.com/msmiech/connectTUdoc/issues/10)).

## Options

1. Lock the office while booking. Works, but only if every piece of code that writes appointments remembers the lock.
2. Transactions with the level *serializable*. PostgreSQL finds the conflict, but callers have to repeat failed transactions.
3. A rule in the database: an exclusion constraint on the office and the time range. No code can get around it, but it only exists in PostgreSQL.

## Decision

Option 3. The check in the backend stays, because it gives a clear message in the normal case. If the database refuses, the caller gets the same message.

## Consequences

- The rule also holds with several backends, and for changes made directly in the database.
- We depend on PostgreSQL and its extension `btree_gist`. Tests already run on PostgreSQL ([0003](0003-flyway-and-postgresql-in-tests.md)).
- If two bookings arrive at the same moment, PostgreSQL can let them wait for each other. It ends this after one second, and one of them succeeds.
- The update stops if stored appointments already overlap. Someone then has to decide which one is right.
