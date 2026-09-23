package com.example.weather.architecture;

import com.example.weather.domain.service.WeatherService;
import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

/** Checks the hexagonal rules on the compiled code. Breaking one fails the build. */
@AnalyzeClasses(packages = "com.example.weather", importOptions = ImportOption.DoNotIncludeTests.class)
class HexagonalArchitectureTest {

    @ArchTest
    static final ArchRule domainUsesOnlyPlainJava = classes()
            .that().resideInAPackage("..domain..")
            .should().onlyDependOnClassesThat().resideInAnyPackage("..domain..", "java..")
            .because("the domain must not depend on frameworks, HTTP clients or DB libraries");

    @ArchTest
    static final ArchRule domainDoesNotUseAdaptersOrConfig = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "..config..");

    @ArchTest
    static final ArchRule restApiUsesTheInputPort = noClasses()
            .that().resideInAPackage("..adapter.input..")
            .should().dependOnClassesThat().areAssignableTo(WeatherService.class)
            .because("the REST adapter must go through the FetchWeatherUseCase interface");

    @ArchTest
    static final ArchRule outputAdaptersImplementOutputPorts = classes()
            .that().resideInAPackage("..adapter.output..")
            .and().haveSimpleNameEndingWith("Adapter")
            .should().implement(DescribedPredicate.describe("an interface from domain.port.output",
                    type -> type.getPackageName().endsWith("domain.port.output")));
}
