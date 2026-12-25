# 6. Spring Security checks the login token

- Status: accepted
- Date: 2026-12-25

## Context

An external authority has to authenticate every request (SEC-01). The 2019 code did this with its own security filter, which passed the token to the Firebase library. The filter worked, but we had to maintain security code ourselves, only Firebase could be the authority, and no test could check a real token ([#53](https://github.com/msmiech/connectTUdoc/issues/53)).

## Options

1. Keep the filter and hide Firebase behind an interface. Little work, but the security code stays ours.
2. Use Spring Security as an OAuth2 resource server. It checks signed tokens (JWT) of any authority that publishes its keys in the standard way (OpenID Connect discovery). Firebase does.
3. Run our own login. This contradicts SEC-01.

## Decision

Option 2. Two settings name the authority and the application that a token must be made for. They have no default: without them, the backend does not start.

We add two checks of our own, because Spring accepts such tokens: a token must name a user, and it must expire. The backend also refuses to start if the audience is empty, because Spring would then skip that check silently.

Name and email of a new patient come from the token too, not from a call to Firebase.

## Consequences

- Firebase can be exchanged through settings. The Firebase library stays for notifications only.
- Tests sign real tokens with their own small authority, so they cover expired and forged ones.
- Clients send `Authorization: Bearer <token>` instead of `X-Firebase-Auth`. A missing or refused token gives 401 instead of 403. The archived clients would need this change.
- The backend must reach the authority for its keys. If it cannot, every request with a token fails with an error, and nobody gets access.
- A token stays valid until it expires, even if the account is blocked meanwhile. This was the same before. Roles are not affected, because they come from our database.
