package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.ProfileId;

public record ProfileOption(ProfileId id, String system, String edition) {}
