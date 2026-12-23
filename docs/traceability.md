# Traceability

Each step points to the next one, so you can follow a line of code to its reason and back:

| From | To | Link |
|---|---|---|
| Requirement | Issue | the issue names the ID or the gap |
| Issue | Pull request | `Closes #n` in the description |
| Pull request | Commits | merge commit; footers `Refs #n` and `Req: SEC-04` |
| Requirement | Test or CI check | the test or workflow names the ID in a comment |

To find every change for one requirement:

```
git log --grep "Req:.*SEC-04"
```

A table of requirements, tests and pull requests is generated from these links. CI shows it in the summary of each *Traceability* run. To print it locally:

```
python scripts/traceability.py
```

The check fails if a requirement is marked *done* but no test or workflow names it, or if a test names an ID that does not exist. It cannot tell whether a test is good enough; that is part of the review.

Work from 2019 has no such links, and none are added afterwards.
