# connectTUdoc

A prototype that connects patients and doctors' offices: office search, appointments, chat and patient registration. It started as a course project at TU Wien in winter 2018/19. Since December 2026, the backend is being refreshed step by step.

> **Status: refresh in progress. The backend does not compile yet.** The version published in 2019 still refers to an old package name. Issue [#5](https://github.com/msmiech/connectTUdoc/issues/5) fixes this and brings the tests into CI.

This is a prototype for learning and demonstration. Do not use it for real patient data.

## What is here

| Part | State |
|---|---|
| `backend/` | Spring Boot 2.1, Java 11, PostgreSQL. Being refreshed: current versions, Kotlin, permissions. |
| `legacy/` | Angular and Android clients from 2019. Archived, they do not run. [Why](legacy/README.md) |
| `docs/` | [Requirements](docs/requirements.md) and [decisions](docs/adr) |

## Login and permissions

The course set one central requirement: every request is checked by an external authority, and the backend stores no keys.

**Today (code from 2019):** The client signs in with Firebase and sends the token with each request. The backend asks the Firebase library to verify it and learns the user's ID. Office search and free appointments are public.

**Known gap:** The backend knows who is calling but does not check what that person may do. Any logged-in user can reach the data of other offices ([#8](https://github.com/msmiech/connectTUdoc/issues/8)).

**Planned:** An office becomes a workspace with members and roles: patient, assistant and doctor. The external authority still says who someone is. The backend decides what they may do, and refuses by default.

## Known limits

- Chat encryption, video calls and the medication scan were part of the clients and are archived with them. The backend stores the message text it receives.
- Two people can book the same time at the same moment ([#10](https://github.com/msmiech/connectTUdoc/issues/10)).
- Registration codes are too short ([#9](https://github.com/msmiech/connectTUdoc/issues/9)).

## Who built what

**2018/19:** a team of five students. My part was the backend features (appointments, offices, chat storage, patient registration) and the web client. Teammates built the original login, the Android app and the deployment.

**Since December 2026:** the refresh is my work, done with AI assistance (Claude). AI writes most of the code and text. I decide on direction and design, and I review every pull request before it is merged. Each pull request says what AI did.

There is no licence yet, because that needs the consent of the whole team. Until then, all rights stay with the authors.

## Screenshots from 2019

<p>
  <img height="400" alt="Calendar in the web client and appointment list in the Android app" src="resources/screenshots/appointments-screen.PNG">
  <img height="400" alt="Office search on a map in the Android app" src="resources/screenshots/map-screen.PNG">
  <img height="400" alt="Chat in the Android app" src="resources/screenshots/mobile-chat-screen.PNG">
</p>
