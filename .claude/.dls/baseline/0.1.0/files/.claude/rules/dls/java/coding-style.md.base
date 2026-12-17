---
paths: "**/*.java, **/pom.xml, **/build.gradle*"
---
# Java coding style (dls)

- Respect the Java level in `components[].version.java`; do not use newer language or API features (for example no `var`, records or text blocks on Java 8).
- Spring Boot 2.x uses `javax.*`, Spring Boot 3.x uses `jakarta.*`; never mix them.
- Constructor injection only; no field `@Autowired`. Keep controllers thin and put logic in services.
- Use the Maven or Gradle wrapper (`mvnw`, `gradlew`), never a globally installed build tool, and never commit build output (`target/`, `build/`).
- No `catch (Exception)` that swallows errors; no `System.out` in production code.
