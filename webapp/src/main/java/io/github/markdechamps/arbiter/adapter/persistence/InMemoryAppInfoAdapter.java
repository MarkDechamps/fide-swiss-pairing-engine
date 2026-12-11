package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.AppInfoPort;
import io.github.markdechamps.arbiter.domain.LibraryVersion;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

/** Reads the library version from the Maven metadata packaged in the library core jar. */
public class InMemoryAppInfoAdapter implements AppInfoPort {
    private static final String POM_PROPERTIES =
            "META-INF/maven/io.github.markdechamps/fide-swiss-pairing-engine-core/pom.properties";

    private final LibraryVersion version = readVersion();

    @Override
    public LibraryVersion libraryVersion() {
        return version;
    }

    private static LibraryVersion readVersion() {
        try (InputStream in = Tournament.class.getClassLoader().getResourceAsStream(POM_PROPERTIES)) {
            if (in == null) {
                return new LibraryVersion("unknown");
            }
            Properties properties = new Properties();
            properties.load(in);
            return new LibraryVersion(properties.getProperty("version", "unknown"));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
