# Rules for AI agents

- Never commit directly to `main`; never rebase or force-push pushed commits.
- Write commit subjects as Conventional Commits, imperative, about 60 characters; the body only explains why.
- Add `Refs #n` and, if one applies, `Req: <ID>` footers to commits.
- Do not add CHANGELOG entries until a release is prepared; check merged pull requests instead.
- Fill in the pull request template, naming requirement IDs from `docs/requirements.md` or stating none.
- Do not reuse code from `legacy/` without changes; it has security flaws.
- Use vendor-agnostic agent resources (AGENTS.md, .agents/skill/...)
