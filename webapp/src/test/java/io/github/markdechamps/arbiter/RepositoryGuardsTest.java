package io.github.markdechamps.arbiter;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class RepositoryGuardsTest {

    private static final Path ROOT = Path.of("..").toAbsolutePath().normalize();

    private static String read(String relative) throws IOException {
        return Files.readString(ROOT.resolve(relative));
    }

    @Test
    @Tag("SKELETON-1")
    void SKELETON_1_webapp_is_not_a_module_of_the_root_pom_and_has_a_spring_boot_parent() throws IOException {
        assertThat(read("pom.xml")).doesNotContain("<module>webapp</module>");
        assertThat(read("webapp/pom.xml")).contains("spring-boot-starter-parent");
        assertThat(ROOT.resolve("webapp/src/main/resources/templates/home.html")).exists();
    }

    @Test
    @Tag("SKELETON-1")
    void SKELETON_1_webapp_is_a_runnable_single_module_with_layout_and_home_templates() throws IOException {
        assertThat(read("webapp/pom.xml")).doesNotContain("<modules>");
        assertThat(ROOT.resolve("webapp/src/main/resources/templates/layout.html")).exists();
        assertThat(ROOT.resolve("webapp/src/main/resources/templates/home.html")).exists();
    }

    @Test
    @Tag("SKELETON-6")
    void SKELETON_6_webapp_workflow_runs_the_three_steps_in_order() throws IOException {
        assertThat(ROOT.resolve(".github/workflows/webapp.yml")).exists();
        String wf = read(".github/workflows/webapp.yml");

        assertThat(wf).contains("push:", "pull_request:", "webapp/**", ".github/workflows/webapp.yml");
        assertThat(wf).contains("ubuntu-latest", "temurin", "java-version: 25", "cache: maven");
        int install = wf.indexOf("./mvnw -B -q -pl core -am install -DskipTests");
        int playwright = wf.indexOf("install --with-deps chromium");
        int verify = wf.indexOf("./mvnw -B -f webapp/pom.xml verify");
        assertThat(install).isNotNegative();
        assertThat(playwright).isGreaterThan(install);
        assertThat(verify).isGreaterThan(playwright);
    }

    @Test
    @Tag("SKELETON-7")
    void SKELETON_7_pom_has_no_security_or_persistence_dependencies() throws IOException {
        assertThat(new io.github.markdechamps.arbiter.adapter.persistence.InMemoryAppInfoAdapter().libraryVersion())
                .as("the only persistence is the working in-memory adapter")
                .isNotNull();
        assertThat(read("webapp/pom.xml"))
                .doesNotContain("spring-security", "starter-data", "starter-jdbc", "starter-jpa", "hibernate");
    }
}
