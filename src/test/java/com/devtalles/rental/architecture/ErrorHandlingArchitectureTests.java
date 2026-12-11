package com.devtalles.rental.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "com.devtalles.rental",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class ErrorHandlingArchitectureTests {

    @ArchTest
    static final ArchRule EXCEPTIONS_EXTEND_A_BASE = classes()
            .that().resideInAPackage("..exception..")
            .should().beAssignableTo("com.devtalles.rental.shared.error.NotFoundException")
            .orShould().beAssignableTo("com.devtalles.rental.shared.error.BusinessRuleException");

    @ArchTest
    static final ArchRule EXCEPTIONS_LIVE_IN_EXCEPTION_PACKAGE = classes()
            .that().areAssignableTo("com.devtalles.rental.shared.error.NotFoundException")
            .or().areAssignableTo("com.devtalles.rental.shared.error.BusinessRuleException")
            .and().resideOutsideOfPackage("..shared.error..")
            .should().resideInAPackage("..exception..");

    @ArchTest
    static final ArchRule HANDLER_ONLY_KNOWS_THE_BASES = noClasses()
            .that().haveFullyQualifiedName("com.devtalles.rental.shared.error.GlobalExceptionHandler")
            .should().dependOnClassesThat().resideInAPackage("com.devtalles.rental..exception..");
}
