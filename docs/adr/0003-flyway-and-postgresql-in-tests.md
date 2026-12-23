# 3. Flyway for the tables, PostgreSQL in the tests

- Status: accepted
- Date: 2026-12-23

## Context

Hibernate created all tables anew at every start, so all data was lost. The tests ran on H2, which does not know every PostgreSQL rule. Appointments will need such a rule against overlaps ([#10](https://github.com/msmiech/connectTUdoc/issues/10)).

## Options

For the tables:

1. Flyway: numbered SQL files. Apache 2.0 licence.
2. Liquibase: a list of changes with IDs and conditions. Functional Source License since version 5.

For the tests:

1. H2 in its PostgreSQL mode.
2. A real PostgreSQL that Testcontainers starts.

## Decision

Flyway, and real PostgreSQL in the tests.

## Consequences

- Data survives a restart. Hibernate only checks at the start that tables and classes match.
- Demo data belongs to the profile `demo`. Without it, the application starts with empty tables.
- A released migration is never edited. A new one is added.
- Running the tests needs Docker, and they take longer.
