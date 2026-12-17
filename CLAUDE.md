<!-- dls-harness:begin (managed by dls-harness, edits inside are merged on update) -->
## dls harness

The dls AI engineering harness is installed in this repository (plugin `dls@dls-harness`).

- Entry points are the `/dls:*` skills (for example `/dls:run`); check the installation with `dls-harness doctor`.
- Non-negotiable rules live in `.claude/rules/dls/`; project configuration in `.claude/dls-harness.yml`.
- Project documentation standard: `docs/` (overview, conventions, glossary, ADRs, contracts). Specs and tasks live in GitHub Issues.
- Never commit secrets; the guards and the repository hooks enforce it.
<!-- dls-harness:end -->
