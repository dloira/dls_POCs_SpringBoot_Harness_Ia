# Security (dls)

- Never write, print, log or commit secrets: tokens, passwords, connection strings, private keys, `.env*` files. Use environment variables or a secret store.
- Do not read files matched by the deny rules in `.claude/settings.json` (`.env*`, `*.pem`, `*.key`, `*.pfx`, `id_rsa`, ...).
- Test data is synthetic. If a secret leaks, stop, rotate it and tell a human; do not rewrite history on your own.
- The secret scanner runs in the agent guards and in the git hooks `pre-commit` and `pre-push`. Never bypass it (`--no-verify`).
- `.claude/dls-secrets-allow.yml` is edited by humans only, and every entry needs a justification.
