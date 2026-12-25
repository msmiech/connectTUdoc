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
- `StructureTest` lists the classes in `domain` and `application` that still use Spring or JPA. A new one fails the test, and so does a listed class that no longer needs a framework, so the list can only get shorter.
- Firebase, the place where files are stored, the login token and the HTTP status of most errors are only known to adapters.
- The features still use each other in both directions, for example offices and appointments. The test does not check this.

## What we leave open

27 classes stay on the list for now, so QR-04 stays open:

- 12 database classes that also contain rules, such as `ChatThread.roleOf`. Without JPA, each would need a second class and code that copies between them. That is a lot of code for a backend of this size. The rules in them are plain functions and can be tested without a database.
- 9 interfaces with queries. Spring Data writes the code for them.
- 6 use cases. They use Spring for transactions, for finding each other and for some error answers.

It is worth splitting a class once its rules and its tables change for different reasons.
