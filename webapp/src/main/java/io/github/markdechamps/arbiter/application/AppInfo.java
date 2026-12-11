package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.AppName;
import io.github.markdechamps.arbiter.domain.LibraryVersion;

public record AppInfo(AppName name, LibraryVersion libraryVersion) {}
