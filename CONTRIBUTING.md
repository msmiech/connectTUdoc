# How we work

## From issue to release

1. **Issue.** Describes the problem and when it is done.
2. **Branch.** Starts from `main`, is short-lived and is named `<issue>-<slug>`, for example `8-office-permissions`.
3. **Commits.** One logical change each, as [Conventional Commits](https://www.conventionalcommits.org): `fix(auth): reject expired tokens`. The subject is imperative and has up to about 60 characters. A body only explains why.
4. **Pull request** into `main`, small enough to review in one sitting. It is merged with a merge commit, so the single commits stay visible.
5. **Release.** A pull request sets the version in `backend/pom.xml` and writes the entry in `CHANGELOG.md`. After the merge, an annotated tag `vX.Y.Z` on `main` starts CI, which prepares a draft with the test report, the table of requirements and the list of all components. A person checks and publishes it.

`main` receives no direct commits. Pushed commits are not rebased or force-pushed. Fixes go to `main` first.

## Commit footers

```
Refs #8
Req: SEC-04
```

`Refs` names the issue. `Req` names the requirement, if there is one. Both link a line of code back to its reason.

## Decisions

A decision that is hard to reverse or not obvious gets a short record in `docs/adr`, in [MADR](https://adr.github.io/madr/) format. Accepted records are not rewritten. A new record replaces an old one.
