# 4. Check permissions in the services

- Status: accepted
- Date: 2026-12-24

## Context

The login says who is calling. Nothing checked what that person may do ([#8](https://github.com/msmiech/connectTUdoc/issues/8)). The answer depends on stored data: who the patient of a chat is, and who works at the office.

## Options

1. URL rules in the security filter. They see the path and the user, but not who a chat belongs to.
2. Annotations on the controllers (`@PreAuthorize`). Easy to forget on a new endpoint, and the rule is a string that calls code.
3. Checks in the services. A function that returns or changes protected data needs the user's ID to be called.
4. Row level security in PostgreSQL. Also covers mistakes in queries, but the database has to know the user of each request.

## Decision

Option 3. The rule itself is a plain function next to the data, such as `ChatThread.roleOf(uid)`. It returns no role by default.

If someone has no access, the answer is 404, the same as for a record that does not exist. A 403 would confirm that the record exists.

## Consequences

- A new endpoint cannot forget the check, because the service asks for the user's ID.
- The role comes from the database at each request. Staff who leave an office lose access at once.
- A caller with a typing error and a caller without access see the same answer. This makes mistakes harder to find.
- Queries that return lists need their own rule and test.
