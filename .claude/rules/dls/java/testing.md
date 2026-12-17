---
paths: "**/*.java, **/pom.xml, **/build.gradle*"
---
# Java testing (dls)

- JUnit 5 on new code unless the module is still on JUnit 4; do not mix both in one class.
- Run tests with the configured `test` and `verify` commands (wrapper, batch mode); `verify` also checks the coverage gate.
- Unit tests do not start a Spring context; slice tests (`@WebMvcTest`, `@DataJpaTest`) for the web and data layers; Testcontainers only where a real database is required.
- One behaviour per test, name by behaviour; no `Thread.sleep`.
