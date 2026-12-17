# Testing (dls)

- Write the failing test first, then the code (red, green, refactor). A bug fix starts with a test that reproduces it.
- Coverage gate: at least the value of `gates.coverage` in `.claude/dls-harness.yml` (shipped default 80). Never lower it.
- Run the component commands from `.claude/dls-harness.yml` (restore, build, test, verify). Do not invent commands.
- Tests are deterministic and offline: no real network, no real credentials, no wall-clock sleeps.
- Never skip or delete a failing test to get green; fix the cause or open an issue.
