package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.AppInfoPort;
import io.github.markdechamps.arbiter.domain.LibraryVersion;

public class InMemoryAppInfoAdapter implements AppInfoPort {
    @Override
    public LibraryVersion libraryVersion() {
        return null;
    }
}
