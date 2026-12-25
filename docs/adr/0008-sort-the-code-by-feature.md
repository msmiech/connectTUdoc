# 8. Sort the code by feature

- Status: accepted
- Date: 2026-12-25

## Context

The packages of 2019 were named after technical roles: `controller`, `service`, `dao`, `dto`, `model`. To understand appointments, you had to open six of them. Nothing showed which classes contain rules and which only connect to HTTP or the database ([#74](https://github.com/msmiech/connectTUdoc/issues/74)).

## Options

1. Keep the technical packages.
2. One package for each feature, without further rules.
3. One package for each feature, with three layers inside, guarded by a test.
4. One Maven module for each feature. The compiler guards the borders, but the features use each other in both directions, so this needs a redesign first.

## Decision

Option 3. The features are `appointment`, `chat`, `medicine`, `office` and `patient`. What several of them need is in `common`. The layers are:

- `domain`: data and rules. Uses no other layer.
- `application`: use cases. Uses the domain, but no adapter.
- `adapter`: HTTP, files, Firebase and settings.

[`StructureTest`](../../backend/src/test/kotlin/at/connectTUdoc/backend/StructureTest.kt) checks this with ArchUnit.

## Consequences

- Everything about a feature is in one place.
- 33 classes in `domain` and `application` still use Spring, JPA or Firebase. The test lists them. A new one fails the test, and so does a listed class that no longer needs a framework, so the list can only get shorter. Until it is empty, QR-04 stays open.
- The features still use each other in both directions, for example offices and appointments. The test does not check this.
