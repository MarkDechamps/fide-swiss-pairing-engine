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
            .dependOnClassesThat(com.tngtech.archunit.base.DescribedPredicate.describe(
                    "are internal to the library (not tournament, pairing, standings or trf)",
                    c -> c.getPackageName().startsWith("io.github.markdechamps.fideswiss")
                            && !c.getPackageName().equals("io.github.markdechamps.fideswiss.tournament")
                            && !c.getPackageName().equals("io.github.markdechamps.fideswiss.pairing")
                            && !c.getPackageName().equals("io.github.markdechamps.fideswiss.standings")
                            && !c.getPackageName().equals("io.github.markdechamps.fideswiss.trf")));

    private static void assertWiredAsDesigned() {
        assertThat(dependenciesOf(BASE + ".adapter.web.HomeController")).contains(BASE + ".application.GetAppInfo");
        assertThat(dependenciesOf(BASE + ".adapter.persistence.InMemoryAppInfoAdapter"))
                .contains(BASE + ".application.AppInfoPort");
        assertThat(dependenciesOf(BASE + ".application.GetAppInfo")).contains(BASE + ".application.AppInfoPort");
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_the_app_has_classes_to_check() {
        assertWiredAsDesigned();
        assertThat(APP.size()).isGreaterThan(5);
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_domain_depends_on_no_spring_application_adapter_or_web_classes() {
        assertWiredAsDesigned();
        domainIsPure(BASE + ".domain..").check(APP);
        assertThat(APP.stream().filter(c -> c.getPackageName().startsWith(BASE + ".domain")).count())
                .isGreaterThan(0);
    }

    private static Set<String> dependenciesOf(String className) {
        return APP.get(className).getDirectDependenciesFromSelf().stream()
                .map(d -> d.getTargetClass().getName())
                .collect(Collectors.toSet());
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_application_does_not_depend_on_adapters() {
        assertWiredAsDesigned();
        APPLICATION_DOES_NOT_USE_ADAPTERS.check(APP);
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_adapters_depend_inward_only() {
        assertThat(dependenciesOf(BASE + ".adapter.web.HomeController"))
                .as("the controller calls the GetAppInfo use case")
                .contains(BASE + ".application.GetAppInfo");
        assertThat(dependenciesOf(BASE + ".adapter.persistence.InMemoryAppInfoAdapter"))
                .as("the adapter implements the outbound port")
                .contains(BASE + ".application.AppInfoPort");
        PERSISTENCE_DOES_NOT_USE_WEB.check(APP);
        noClasses().that().resideInAPackage(BASE + ".adapter.web..").should().dependOnClassesThat()
                .resideInAPackage(BASE + ".adapter.persistence..").check(APP);
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_app_code_uses_only_the_library_public_api() {
        assertThat(dependenciesOf(BASE + ".application.GetAppInfo"))
                .as("the use case reads the version through the port")
                .contains(BASE + ".application.AppInfoPort", BASE + ".application.AppInfo");
        assertThat(APP.stream()
                        .filter(c -> c.getPackageName().startsWith(BASE + ".adapter.persistence"))
                        .flatMap(c -> c.getDirectDependenciesFromSelf().stream())
                        .map(d -> d.getTargetClass().getPackageName()))
                .as("the in-memory adapter reads the version from the library's public API")
                .anyMatch(p -> p.startsWith("io.github.markdechamps.fideswiss"));
        ONLY_PUBLIC_LIBRARY_API.check(APP);
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_source_packages_are_exactly_domain_application_and_the_two_adapters() {
        assertWiredAsDesigned();
        Set<String> packages = APP.stream()
                .map(c -> c.getPackageName())
                .filter(p -> !p.equals(BASE))
                .collect(Collectors.toCollection(TreeSet::new));

        assertThat(packages)
                .containsExactlyInAnyOrder(
                        BASE + ".domain", BASE + ".application", BASE + ".adapter.web", BASE + ".adapter.persistence");
    }

    @Test
    @Tag("SKELETON-4")
    void SKELETON_4_rules_fail_when_a_dependency_is_violated() {
        assertWiredAsDesigned();
        JavaClasses violating = new ClassFileImporter().importPackages(BASE + ".fixture");

        assertThatThrownBy(() -> domainIsPure(BASE + ".fixture.domain..").check(violating))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    @Tag("AC-7")
    void AC_7_profiles_are_read_through_an_application_port_not_the_library_or_an_adapter() {
        assertThat(APP.contain(BASE + ".application.ProfileCatalogue")).isTrue();
        assertThat(dependenciesOf(BASE + ".application.CreateTournament"))
                .contains(BASE + ".application.ProfileCatalogue");
        assertThat(APP.stream()
                        .filter(c -> c.getPackageName().startsWith(BASE + ".adapter.persistence"))
                        .flatMap(c -> c.getAllRawInterfaces().stream())
                        .map(i -> i.getName()))
                .as("an adapter implements the catalogue port")
                .contains(BASE + ".application.ProfileCatalogue");
        noClasses().that().resideInAPackage(BASE + ".adapter.web..").should().dependOnClassesThat()
                .resideInAPackage("io.github.markdechamps.fideswiss..").check(APP);
    }
}
