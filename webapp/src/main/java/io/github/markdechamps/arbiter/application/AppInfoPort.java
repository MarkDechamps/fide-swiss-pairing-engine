package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.LibraryVersion;

public interface AppInfoPort {
    LibraryVersion libraryVersion();
}
