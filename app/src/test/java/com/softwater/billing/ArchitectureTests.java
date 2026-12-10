package com.softwater.billing;

import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import org.junit.jupiter.api.Test;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

class ArchitectureTests {

    @Test
    void calcIsPure() {
        var calculator = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.softwater.billing.calc");

        classes().that().resideInAPackage("com.softwater.billing.calc..")
                .should().onlyDependOnClassesThat().resideInAnyPackage(
                        "com.softwater.billing.calc..",
                        "java..",
                        "com.softwater.platform.api..",
                        "com.softwater.ledger.api..",
                        "com.softwater.customers.api..",
                        "com.softwater.identity.api..")
                .check(calculator);
    }
}
