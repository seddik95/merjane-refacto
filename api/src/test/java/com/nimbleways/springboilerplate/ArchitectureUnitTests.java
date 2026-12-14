package com.nimbleways.springboilerplate;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.nimbleways.springboilerplate",
        importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureUnitTests {

    @ArchTest
    static final ArchRule domain_should_not_depend_on_outer_layers_or_spring =
            noClasses()
                    .that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..contollers..",
                            "..application..",
                            "..infrastructure..",
                            "..repositories..",
                            "org.springframework..");

    @ArchTest
    static final ArchRule application_should_not_depend_on_web_or_infrastructure =
            noClasses()
                    .that().resideInAPackage("..application..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..contollers..",
                            "..infrastructure..",
                            "..repositories..");

    @ArchTest
    static final ArchRule controller_should_not_depend_on_repositories_or_infrastructure =
            noClasses()
                    .that().resideInAPackage("..contollers..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..infrastructure..",
                            "..repositories..");
}
