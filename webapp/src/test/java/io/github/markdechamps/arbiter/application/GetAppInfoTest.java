package io.github.markdechamps.arbiter.application;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.markdechamps.arbiter.domain.AppName;
import io.github.markdechamps.arbiter.domain.LibraryVersion;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

class GetAppInfoTest {

    @Test
    @Tag("SKELETON-3")
    void SKELETON_3_returns_the_app_name_and_the_version_the_port_supplies() {
        AppInfoPort fake = () -> new LibraryVersion("9.9.9");

        AppInfo info = new GetAppInfo(fake).execute();

        assertThat(info).isNotNull();
        assertThat(info.name()).isEqualTo(new AppName("Arbiter"));
        assertThat(info.libraryVersion()).isEqualTo(new LibraryVersion("9.9.9"));
    }
}
