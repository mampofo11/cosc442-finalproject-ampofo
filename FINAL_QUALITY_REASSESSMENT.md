# Task 8: Final software-quality reassessment

## Assessment scope

This comparison uses the inherited baseline recorded in `INITIAL_BASELINE.md` and the final
JaCoCo/Surefire reports generated at commit `b9c9acc` (`Add hidden Turing Easter egg`). The project
uses the same Maven test suite and JaCoCo instrumentation for both measurements. Coverage is an
indicator of exercised code, not proof that behavior is correct.

## Before and after

| Measure | Inherited baseline | Final | Change |
|---|---:|---:|---:|
| Automated tests | 14 passing | 35 passing | +21 tests |
| Line coverage | 30.5% (1,847/6,056) | 43.1% (2,631/6,105) | +12.6 percentage points |
| Branch coverage | 20.6% (665/3,228) | 35.5% (1,154/3,253) | +14.9 percentage points |
| SpotBugs priority-2 findings | 47 | 48 | +1 warning |

Final test result: `.\mvnw.cmd -B clean test` reported **BUILD SUCCESS**, 35 tests, and zero
failures, errors, or skips. GitHub Actions run 7 also passed and uploaded the `jacoco-report`
artifact. The final SpotBugs scan completed successfully; all 48 reported findings were priority 2.
Constructor exception and mutable-representation warnings remain common. These are findings to
review, not confirmed defects.

The source totals changed as the project grew, so the percentage-point comparison is informative
but not a like-for-like measurement of an unchanged codebase. Final JaCoCo package results show
`gen` at 78.3% line and 71.1% branch coverage. `persist` remains substantially weaker at 19.9% line
and 14.1% branch coverage.

## Quality work and evidence

- Added an ArchUnit test enforcing the documented boundary that production game-rule packages
  outside `ui` and `app` must not depend on JavaFX.
- Added risk-based deterministic-generation and replay-prefix checks, and regression tests for the
  confirmed poison, full-inventory purchase, and stacked quest-page defects.
- Implemented the selected Throwable Potions feature with focused effect, refusal, compatibility,
  and replay tests. Added a cosmetic, case-insensitive Turing-name Easter egg with tests showing it
  does not record an action or change gameplay state.
- Expanded the GitHub Actions workflow to run tests on Java 17 and publish the JaCoCo report.

The architecture rule verifies one specific dependency constraint; it is not a general architecture
or behavior proof. Likewise, increased test count and coverage do not establish that all game
behaviors are correct.

## Remaining risks and recommendation

- GitHub Issues #1 (save/continue state report) and #7 (guardian/trapdoor report) remain open and
  unconfirmed. They should not be described as defects without reproduction.
- Persistence remains a priority for additional risk-based tests, especially around save, continue,
  and replay edge cases.
- Review the 48 SpotBugs warnings and determine which merit fixes; this scan alone does not establish
  that any finding is an actual bug.
- Continue testing the boundary cases and seeded behavior introduced by gameplay changes.

**Recommendation:** The final system is suitable for the coursework demonstration and review: the
selected feature and verified fixes have regression coverage, the deterministic/replay concerns
received targeted tests, and CI is green. This is not a production-readiness certification; the
open reports, low persistence coverage, and untriaged static-analysis warnings warrant further
investigation before a production claim.
