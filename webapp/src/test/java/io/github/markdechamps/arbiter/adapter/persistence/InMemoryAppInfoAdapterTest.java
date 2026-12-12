package io.github.markdechamps.arbiter.adapter.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.LibraryVersion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class InMemoryAppInfoAdapterTest {

    @Test
    @Tag("SKELETON-3")
    void SKELETON_3_reports_the_library_core_dependency_version() {
        assertThat(new InMemoryAppInfoAdapter().libraryVersion()).isEqualTo(new LibraryVersion("0.1.0-SNAPSHOT"));
    }
}
