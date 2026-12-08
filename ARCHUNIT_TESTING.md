# Task 4: Architecture testing with ArchUnit

## Why ArchUnit

ArchUnit adds an architecture-testing technique: it checks compiled Java dependencies against a stated design rule.
This project documents that game rules have no JavaFX dependencies and that JavaFX belongs in the UI/application layer.

## Rule and configuration

The test uses ArchUnit 1.4.1 through its JUnit 5 integration. It scans production classes under
`edu.towson.cosc442.halls7800` and excludes test classes. The rule fails if production code outside
`ui` and `app` depends on any `javafx..` class.

## Result

Run on December 7, 2026 with `.\mvnw.cmd -B clean test`:

- **BUILD SUCCESS**
- **15 tests**, 0 failures, 0 errors, 0 skipped
- The ArchUnit architecture rule passed.

The rule confirms that the current compiled code respects this specific dependency boundary; it
does not prove game behavior is correct or enforce every architectural decision.
