package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import io.github.markdechamps.arbiter.domain.ProfileId;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/**
 * Temporary stand-in until the pairing library publishes a profile catalogue. Active only under the
 * "standin-catalogue" Spring profile (the integration tests start the app with it).
 */
@Profile("standin-catalogue")
@Component
public class StandInProfileCatalogue implements ProfileCatalogue {
    @Override
    public List<ProfileOption> profiles() {
        return List.of(
                new ProfileOption(new ProfileId("dutch"), "Dutch System", "2026"),
                new ProfileOption(new ProfileId("burstein"), "Burstein System", "pre-2026"));
    }
}
