# Traceability

Each step points to the next one, so you can follow a line of code to its reason and back:

| From | To | Link |
|---|---|---|
| Requirement | Issue | the issue names the ID or the gap |
| Issue | Pull request | `Closes #n` in the description |
| Pull request | Commits | merge commit; footers `Refs #n` and `Req: SEC-04` |
| Requirement | Test | the test carries the ID as a tag |

To find every change for one requirement:

```
git log --grep "Req:.*SEC-04"
```

The table of requirement, pull request and test will be generated from these links once the tests run (issue #5). Until then, `docs/requirements.md` shows the status. Work from 2019 has no such links, and none are added afterwards.
