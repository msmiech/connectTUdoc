# Archived clients

These are the clients of the 2019 course project, kept as they were. They are not built, tested or maintained, and they do not work with the current backend.

| Folder | What it was |
|---|---|
| `web/` | Angular 7 client for office staff: calendar, office management, patients, chat, video call |
| `mobile/` | Android client in Kotlin 1.3 for patients: office search on a map, appointments, chat, video call, medication scan |

## Why they do not run

- The Firebase settings were removed before publishing. The web client refers to `environment.firebase`, which does not exist here.
- Chat encryption used Virgil Security. A cloud function issued its access tokens, and that function was never published in this repository.
- The medication scan uses `firebase-ml-vision`, which Google has replaced with the standalone ML Kit.

## Do not reuse without changes

- The Android app accepts any server name in a TLS certificate (`RetrofitUtil.kt`), so traffic could be intercepted.
- The Android app allows unencrypted traffic to two development servers (`network_security_config.xml`).
- The web client derives the password that protects the encryption key backup from the login password, and writes request contents to the browser console (`access.service.ts`).

The reasons for archiving are in [decision 2](../docs/adr/0002-archive-the-clients.md).
