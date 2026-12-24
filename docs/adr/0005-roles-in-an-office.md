# 5. Roles in an office

- Status: accepted
- Date: 2026-12-24

## Context

An office is what other platforms call a workspace. The 2019 code stored whether staff are doctors or assistants, but never used it. Any logged-in user could change or delete every office ([#52](https://github.com/msmiech/connectTUdoc/issues/52)).

## Options

1. Only members and others. Simple, but an assistant could remove the doctors.
2. Fixed roles from the data we already have: doctor, assistant, patient.
3. Freely configurable rights per office. Flexible, but nobody has asked for it, and every rule becomes harder to test.

## Decision

Option 2.

| | Patient | Assistant | Doctor |
|---|---|---|---|
| Use own chats and appointments | yes | yes, all of the office | yes, all of the office |
| See, register and decline patients | no | yes | yes |
| Change office and staff, delete office | no | no | yes |

- Any logged-in user can create an office and becomes its first doctor.
- An office always keeps at least one doctor. A person works at one office only.
- Users with no relation to the office get a 404, as decided in [0004](0004-permissions-in-the-services.md). Assistants already know the office, so they get a 403 where only doctors have access.
- Changes are copied field by field. IDs inside a request never lead to records of another office.

## Consequences

- Role and office come from the database at each request, not from the token. A change works at once.
- `AccessTableTest` lists every endpoint with its users. A new endpoint without a line in that table fails the build.
- Staff are added by the ID of their login. They are not asked first. An invitation that they accept would be better, but it needs a client.
