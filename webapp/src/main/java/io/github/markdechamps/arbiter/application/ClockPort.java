package io.github.markdechamps.arbiter.application;

import java.time.Instant;

public interface ClockPort {
    Instant now();
}
