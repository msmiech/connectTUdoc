# Changelog

Follows [Keep a Changelog](https://keepachangelog.com) and [Semantic Versioning](https://semver.org).
Entries are written when a release is prepared. Until then, see the merged pull requests.

## 1.0.0 - 2026-12-29

The first release. It compares with the state of the course project in March 2019, which did not compile. Numbers in brackets are pull requests.

### Added

- Roles in an office: doctors change the office and its staff, assistants manage patients, chats and appointments (#59).
- A demo that starts with one command, with invented data and a local login server (#65).
- Data stays after a restart. Flyway creates and changes the tables (#37).
- The project's tests, a scan for credentials, a code scan and a check of new dependencies run for each pull request (#15, #20).

### Changed

- **Login:** any authority that follows OpenID Connect can sign the tokens, not only Firebase. The token now comes in the header `Authorization: Bearer` instead of `X-Firebase-Auth`. A missing or refused token gives 401 instead of 403 (#62).
- **Registration codes** have eight digits instead of four and are blocked after five wrong attempts (#61).
- The backend is written in Kotlin and runs on Java 25, Spring Boot 4.2 and PostgreSQL 17 (#34, #35, #36, #43, #44, #45, #47).
- The code is sorted by feature, and a test guards the structure (#75, #76).
- The API description moved from `/v2/api-docs` to `/v3/api-docs` (#34).

### Fixed

- Nobody can book a time twice, not even at the same moment (#66).
- Unusual opening hours and appointments over several days no longer block an office or the backend (#69).
- Odd requests get a fitting answer instead of an error of the backend (#73).
- The project compiles again (#15).

### Security

- Chats, attachments and appointments are only open to the patient and the office (#56, #57).
- Only staff can use the patient list of an office, and only doctors can change the office (#59).
- Booking uses the patient and the opening hours from the database instead of trusting the request (#57, #60).
- Database tables are no longer reachable as endpoints of their own (#33).
- The name of an attachment can no longer point to the folder of another chat (#46).
- Passwords, map keys, user IDs and addresses from 2019 are gone from the current files. They remain in the Git history (#12, #13, #24).

### Removed

- The web and Android clients are archived in `legacy/` and do not run (#14).
- The API no longer returns the key fields of a person, which were always empty (#19).

### Known limits

- Domain and use cases still depend on Spring and JPA in 27 classes (QR-04).
- Login and notifications were never tested with a real Firebase project.
- The API offers no way to delete the data of a patient.
