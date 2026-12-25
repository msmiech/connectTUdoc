# Requirements

IDs are stable: they are never reused or renumbered.

**Source:** *README* means the README of 2019. *Code* means derived from what the 2019 code does. *2026* means added during the refresh.

**Status:**
- *2019*: code from 2019 exists, not fully checked since
- *open*: missing or known to be incomplete
- *done*: implemented, with a test or CI check that names the ID
- *retired*: belonged to the archived web or Android client

## Functions

| ID | Requirement | Source | Status |
|---|---|---|---|
| FR-01 | Anyone can search offices by name, speciality or doctor. | Code | 2019 |
| FR-02 | Anyone can see the free appointments of an office on a given day. | Code | 2019 |
| FR-03 | Appointments can be booked, moved and cancelled. They lie in the future, inside office hours, and do not overlap in the same office. | README, code | 2019 |
| FR-04 | A patient joins an office by giving its staff a registration code. | Code | 2019 |
| FR-05 | A patient and an office exchange messages in one chat thread. | README | 2019 |
| FR-06 | Files can be attached to messages. | README | 2019 |
| FR-07 | The other side is notified about a new message. | Code | 2019 |
| FR-08 | A medicine can be looked up by its ID. | Code | 2019 |
| FR-09 | Messages shown to users are in German. | README | 2019 |
| FR-10 | Patient and doctor can hold a video call. | README | retired |
| FR-11 | The app recognises medication with the camera. | README | retired |

## Security

| ID | Requirement | Source | Status |
|---|---|---|---|
| SEC-01 | Every request is authenticated by an external authority. Exceptions are FR-01 and FR-02, which the 2019 code leaves public. | README, code | done |
| SEC-02 | The backend stores no encryption keys. | README | done |
| SEC-03 | Chat messages are encrypted between patient and office. The clients did this; the backend only stores text. | README | retired |
| SEC-04 | Users can only read and change data of offices, chats and appointments they belong to. | 2026 | done |
| SEC-05 | Only doctors of an office can change that office and its staff. | 2026 | done |
| SEC-06 | Registration codes cannot be guessed in practice. | 2026 | done |
| SEC-07 | The repository contains no credentials and no real personal data. | 2026 | done |
| SEC-08 | The API is only reachable over HTTPS. | Code | 2019 |

## Quality

| ID | Requirement | Source | Status |
|---|---|---|---|
| QR-01 | FR-03 also holds when two people book at the same moment. | 2026 | done |
| QR-02 | A clean checkout builds and passes its tests without manual steps. | 2026 | done |
| QR-03 | Java and Spring Boot versions still receive free security updates. | 2026 | done |
| QR-04 | Domain and use cases do not depend on Spring, JPA or Firebase. A test enforces this. | 2026 | open |
| QR-05 | One command starts the backend with demo data. | 2026 | done |
| QR-06 | Data survives a restart. | 2026 | done |
| QR-07 | A request that makes no sense gets a fitting answer and does not end in an error of the backend. | 2026 | done |
