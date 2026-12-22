# 2. Archive the web and Android clients

- Status: accepted
- Date: 2026-12-22

## Context

Neither client can be built and used from this repository. Settings and a cloud function are missing, and their frameworks are from 2018. The refresh is about the backend: login, permissions and appointments.

## Options

1. Archive both with a note.
2. Archive both and write a small new web client.
3. Bring the Android app up to date.

## Decision

Option 1.

## Consequences

- Encrypted chat, video calls and the medication scan cannot be shown. The requirements for them are marked as retired.
- The backend is demonstrated with documented API calls.
- The new API does not have to stay compatible with the old clients.
