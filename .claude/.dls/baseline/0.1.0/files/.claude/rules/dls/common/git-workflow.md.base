# Git workflow (dls)

- Work on `feature/<issue>-<slug>` branches that start from the spec branch `spec/<spec>-<slug>`. Never commit to `master`, `develop` or `release/*`.
- One commit per issue on the spec branch (squash). Pull requests go issue branch -> spec branch -> integration branch, never to a protected branch.
- Never force-push except `--force-with-lease` on `spec/*` and `feature/*` branches you own. Never use `--no-verify`, `reset --hard` on shared work, or rewrite published history.
- Keep commits small and described by what and why. Reference the issue (`Implements #N`).
- Do not change `core.hooksPath` or remove the installed git hooks.
