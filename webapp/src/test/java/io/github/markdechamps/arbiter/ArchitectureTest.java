package io.github.markdechamps.arbiter;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class ArchitectureTest {

    private static final String BASE = "io.github.markdechamps.arbiter";
    private static final JavaClasses APP =
            new ClassFileImporter().withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS).importPackages(BASE);

    static ArchRule domainIsPure(String domainPackage) {
        return noClasses()
                .that()
                .resideInAPackage(domainPackage)
                .should()
                .dependOnClassesThat()
                .resideInAnyPackage(
                        "org.springframework..", BASE + ".application..", BASE + ".adapter..", "jakarta.servlet..");
    }

    static final ArchRule APPLICATION_DOES_NOT_USE_ADAPTERS =
            noClasses().that().resideInAPackage(BASE + ".application..").should().dependOnClassesThat()
                    .resideInAPackage(BASE + ".adapter..");

    static final ArchRule PERSISTENCE_DOES_NOT_USE_WEB = noClasses()
            .that()
            .resideInAPackage(BASE + ".adapter.persistence..")
            .should()
            .dependOnClassesThat()
            .resideInAPackage(BASE + ".adapter.web..");

    static final ArchRule ONLY_PUBLIC_LIBRARY_API = noClasses()
            .that()
            .resideInAPackage(BASE + "..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("io.github.markdechamps.fideswiss..internal..", "io.github.markdechamps.fideswiss.tiebreak..",
                    "io.github.markdechamps.fideswiss.doubleswiss..")
            .allowEmptyShould(true);

    @Test
    @Tag("AC-4")
    void AC_4_the_app_has_classes_to_check() {
        assertThat(APP.size()).isGreaterThan(5);
    }

    @Test
    @Tag("AC-4")
    void AC_4_domain_depends_on_no_spring_application_adapter_or_web_classes() {
        domainIsPure(BASE + ".domain..").check(APP);
        assertThat(APP.stream().filter(c -> c.getPackageName().startsWith(BASE + ".domain")).count())
                .isGreaterThan(0);
    }

    @Test
    @Tag("AC-4")
    void AC_4_application_does_not_depend_on_adapters() {
        APPLICATION_DOES_NOT_USE_ADAPTERS.check(APP);
    }

    @Test
    @Tag("AC-4")
    void AC_4_adapters_depend_inward_only() {
        PERSISTENCE_DOES_NOT_USE_WEB.check(APP);
        noClasses().that().resideInAPackage(BASE + ".adapter.web..").should().dependOnClassesThat()
                .resideInAPackage(BASE + ".adapter.persistence..").check(APP);
    }

    @Test
    @Tag("AC-4")
    void AC_4_app_code_uses_only_the_library_public_api() {
        ONLY_PUBLIC_LIBRARY_API.check(APP);
    }

    @Test
    @Tag("AC-4")
    void AC_4_source_packages_are_exactly_domain_application_and_the_two_adapters() {
        Set<String> packages = APP.stream()
                .map(c -> c.getPackageName())
                .filter(p -> !p.equals(BASE))
                .collect(Collectors.toCollection(TreeSet::new));

        assertThat(packages)
                .containsExactlyInAnyOrder(
                        BASE + ".domain", BASE + ".application", BASE + ".adapter.web", BASE + ".adapter.persistence");
    }

    @Test
    @Tag("AC-4")
    void AC_4_rules_fail_when_a_dependency_is_violated() {
        JavaClasses violating = new ClassFileImporter().importPackages(BASE + ".fixture");

        assertThatThrownBy(() -> domainIsPure(BASE + ".fixture.domain..").check(violating))
                .isInstanceOf(AssertionError.class);
    }
}
