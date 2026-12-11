package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.AppName;

public class GetAppInfo {
    private static final AppName NAME = new AppName("Arbiter");

    private final AppInfoPort port;

    public GetAppInfo(AppInfoPort port) {
        this.port = port;
    }

    public AppInfo execute() {
        return new AppInfo(NAME, port.libraryVersion());
    }
}
