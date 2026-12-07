# Agent instructions

## Project context

- Read `README.md` and the relevant parts of `HOW_TO_PLAY.md`, `BUGS.md`, and `FEATURES.md` before changing behavior.
- The project targets Java 17 and uses the Maven Wrapper. Use `.\mvnw.cmd` on Windows and `./mvnw` on Linux or macOS.
- Preserve deterministic gameplay: the same seed, difficulty, and actions must produce the same results. Preserve save, continue, and replay behavior.
- Keep game rules independent of JavaFX where the existing architecture does so.
- Treat entries in `BUGS.md` as reports to investigate, not confirmed defects. Implement only one `FEATURES.md` alternative unless asked otherwise.

## Change and verification practices

- Inspect existing code and tests before changing behavior. Make focused changes and add regression tests for new or corrected behavior.
- After Java changes, run `.\mvnw.cmd -B clean test` on Windows or `./mvnw -B clean test` on Linux/macOS, and report the actual result.
- JaCoCo reports are generated under `target/site/jacoco/`. Do not treat coverage as proof that behavior is correct.
- SpotBugs can be run with `.\mvnw.cmd -B compile spotbugs:spotbugs` or `./mvnw -B compile spotbugs:spotbugs`. Review findings before describing them as defects.
- Keep generated build output under `target/`; it is excluded by `.gitignore`.
- Summarize changed files, validation performed, and any remaining warnings or limitations.
