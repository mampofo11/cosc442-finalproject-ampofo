package edu.towson.cosc442.halls7800.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(
        packages = "edu.towson.cosc442.halls7800",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureRulesTest {

    @ArchTest
    static final ArchRule game_rules_should_not_depend_on_javafx = noClasses()
            .that().resideOutsideOfPackage("..ui..")
            .and().resideOutsideOfPackage("..app..")
            .should().dependOnClassesThat().resideInAnyPackage("javafx..");
}
