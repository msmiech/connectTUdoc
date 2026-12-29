# connectTUdoc

A prototype that connects patients and doctors' offices: office search, appointments, chat and patient registration. It started as a course project at TU Wien in winter 2018/19. In December 2026, the backend was refreshed step by step.

> **Status:** version 1.0.0 of the backend. The [changelog](CHANGELOG.md) says what changed since 2019.

This is a prototype for learning and demonstration. Do not use it for real patient data.

## What is here

| Part | State |
|---|---|
| `backend/` | Kotlin, Spring Boot 4.2, Java 25, PostgreSQL. One package for each feature. [Why](docs/adr/0008-sort-the-code-by-feature.md) |
| `legacy/` | Angular and Android clients from 2019. Archived, they do not run. [Why](legacy/README.md) |
| `docs/` | [Requirements](docs/requirements.md) and [decisions](docs/adr) |

Run the tests with Java 25 and a running Docker: `sh ./mvnw verify` in `backend/`. They start their own PostgreSQL.

## Try it

You only need Docker. This starts the backend with invented offices and patients, and a small local login server in place of Firebase. The first start takes a few minutes.

```
docker compose up --detach --wait
sh scripts/demo.sh
```

[The script](scripts/demo.sh) logs in as different people and shows who may do what. On Windows, run it in Git Bash.

```
Chat 1 belongs to patient 1 and office 1
200  the patient writes a message
200  an assistant of the office reads it
404  another patient does not even learn that the chat exists
404  neither does a doctor of another office
401  a changed token is refused
Office 1 gets a new name
403  an assistant may not do that
404  a doctor of another office may not either
200  a doctor of office 1 may
```

To try more, get a token for any user of the [demo data](backend/src/main/resources/db/demo/V1_1__demo_data.sql), such as `demo-patient-01` or `demo-staff-01`:

```
curl http://localhost:9100/demo/token -d grant_type=client_credentials -d client_secret=any -d client_id=demo-patient-01
```

Then open the [API page](https://localhost:8443/swagger-ui.html), choose *Authorize* and paste the `access_token`. The browser warns about the certificate, because the demo makes its own. `docker compose down --volumes` stops the demo and deletes its data.

The demo login gives anyone a token for any user, so never run it on a server. To use a real authority, see the settings in [application.properties](backend/src/main/resources/application.properties).

## Login and permissions

The course set one central requirement: every request is checked by an external authority, and the backend stores no keys.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as External authority
    participant B as Backend
    participant D as Database
    C->>A: sign in
    A-->>C: signed token
    C->>B: request with token
    B->>A: fetch public keys (cached)
    B->>B: check signature, issuer, audience, expiry
    Note over B: 401 if the token is not valid
    B->>D: look up the user's role
    Note over B: 403 or 404 if the role is not enough
    B-->>C: answer
```

**Login:** Spring Security checks the token of each request. The authority is a setting. It can be Firebase or any other that follows OpenID Connect. Office search and free appointments are public. Teammates built the original login in 2019; this version is from 2026. [Why it changed](docs/adr/0006-spring-security-checks-the-login-token.md)

**Permissions:** added in 2026. An office is a workspace with members and roles. The external authority says who someone is. The backend decides what they may do, and refuses by default.

- **Patients** use their own chats and appointments.
- **Assistants** also manage the patients, chats and appointments of their office.
- **Doctors** also change the office and its staff.

For everyone else, a chat or an appointment does not exist. [One test](backend/src/test/kotlin/at/connectTUdoc/backend/security/AccessTableTest.kt) lists every endpoint with the users who may call it. The reasons are in the decisions on [permissions](docs/adr/0004-permissions-in-the-services.md) and [roles](docs/adr/0005-roles-in-an-office.md).

## Known limits

- Chat encryption, video calls and the medication scan were part of the clients and are archived with them. The backend stores the message text it receives.
- Login and notifications were never tested with a real Firebase project. The tests and the demo use their own login server.
- The API offers no way to delete the data of a patient.
- Rules and use cases still depend on Spring and JPA in 27 classes. [Why](docs/adr/0008-sort-the-code-by-feature.md)

## Who built what

**2018/19:** a team of five. My part was the backend features (appointments, offices, chat storage, patient registration) and the web client. Teammates built the original login, the Android app and the deployment.

**December 2026:** the refresh is my work, done with AI assistance (Claude). AI writes most of the code and text. I decide on direction and design, and I review every pull request before it is merged. Each pull request says what AI did.

There is no licence yet, because that needs the consent of the whole team. Until then, all rights stay with the authors.

## Screenshots from 2019

<p>
  <img height="400" alt="Calendar in the web client and appointment list in the Android app" src="resources/screenshots/appointments-screen.PNG">
  <img height="400" alt="Office search on a map in the Android app" src="resources/screenshots/map-screen.PNG">
  <img height="400" alt="Chat in the Android app" src="resources/screenshots/mobile-chat-screen.PNG">
</p>
