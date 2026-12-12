package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import java.util.List;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

/** Offers no profiles until the pairing library publishes a profile catalogue. */
@Profile("!standin-catalogue")
@Component
public class EmptyProfileCatalogue implements ProfileCatalogue {
    @Override
    public List<ProfileOption> profiles() {
        return List.of();
    }
}
