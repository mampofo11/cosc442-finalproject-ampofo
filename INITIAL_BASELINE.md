# Initial Software Quality Baseline

## Baseline environment

- Date recorded: December 6, 2026
- Project state: Starter project, before significant changes
- Operating system: Windows 11, 64-bit
- Java: Eclipse Temurin OpenJDK 17.0.21.1
- Maven: 3.9.16 via Maven Wrapper

## Existing test and coverage results

I ran `.\mvnw.cmd -B clean test`. The reported result was **BUILD SUCCESS**: 14 tests, 0 failures, 0 errors, and 0 skipped.

The JaCoCo report showed 4,209 missed lines out of 6,056 total. That means 1,847 lines were covered, or approximately **30.5% line coverage** (calculated from the report totals).

## Initial risk indicators

- `BUGS.md` contains five player-reported issues: poison despite fully absorbed damage, a shop purchase taking gold without delivering the item, quest pages being counted incorrectly, a continued save restoring the wrong state, and a trapdoor bypassing a guardian. These reports have not yet been confirmed.
- `FEATURES.md` contains two alternative feature requests; one will need to be selected later.
- The reported 14-test suite and approximately 30.5% line coverage provide a starting point, but coverage alone does not establish how effective the tests are.

- JaCoCo instruction coverage: 30% (10,800 of 35,433 instructions covered).
- JaCoCo branch coverage: 20% (665 of 3,228 branches covered).

## Initial assessment

- **Strength:** The project has a Maven Wrapper, an existing JUnit test suite, a JaCoCo report, and a starter GitHub Actions workflow, according to the project documentation. The previously reported test run passed.
- **Strength:** The README documents seeded runs and save/replay behavior, which provide useful targets for regression testing.
- **Concern:** Coverage is modest, especially branch coverage. The report indicates many lines and branches were not executed during that test run; coverage does not tell us whether the executed behavior was checked correctly.

## SpotBugs baseline

I ran `.\mvnw.cmd -B compile spotbugs:spotbugs`. The build succeeded, and `target/spotbugsXml.xml` contains 47 priority-2 findings: 23 constructor warnings, 18 mutable-representation warnings, 3 field-visibility warnings, and 3 other findings. These are warnings to investigate, not confirmed defects. The odd-number check warning may merit particular review because SpotBugs says it may fail for negative values.