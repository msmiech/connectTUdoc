# 1. Refresh the backend in small steps

- Status: accepted
- Date: 2026-12-22

## Context

The backend dates from 2019 and does not compile as published. Its versions no longer get security updates, and login is checked but permissions are not. It also has 194 active test methods and working domain rules for appointments, offices and chats.

## Options

1. Start again from an empty project.
2. Make the old code build, let its tests run, then change it step by step.

## Decision

Option 2. The order is: build and tests, upgrade, conversion to Kotlin, then login and permissions, then the other features.

## Consequences

- The existing tests show whether an upgrade or conversion changes behaviour.
- History shows what the team built in 2019 and what was changed in 2026.
- For a while, old and new structure exist side by side.
- It takes more pull requests than a rewrite.
