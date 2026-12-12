package io.github.markdechamps.arbiter.adapter.persistence;

import io.github.markdechamps.arbiter.application.ProfileCatalogue;
import io.github.markdechamps.arbiter.application.ProfileOption;
import io.github.markdechamps.arbiter.domain.ProfileId;
import java.util.List;
import org.springframework.stereotype.Component;

/** Temporary stand-in until the pairing library publishes a profile catalogue. */
@Component
public class StandInProfileCatalogue implements ProfileCatalogue {
    @Override
    public List<ProfileOption> profiles() {
        return List.of(
                new ProfileOption(new ProfileId("dutch"), "Dutch System", "Edition 2017"),
                new ProfileOption(new ProfileId("burstein"), "Burstein System", "Edition 2023"));
    }
}
