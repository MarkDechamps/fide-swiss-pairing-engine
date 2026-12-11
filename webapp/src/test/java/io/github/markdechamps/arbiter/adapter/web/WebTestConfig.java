package io.github.markdechamps.arbiter.adapter.web;

import io.github.markdechamps.arbiter.support.Fixtures;
import java.time.Clock;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

/** Replaces the outbound adapters with a seeded repository, a counting engine and a stepping clock. */
@TestConfiguration
class WebTestConfig {
    @Bean
    @Primary
    Fixtures.InMemoryRepository testRepository() {
        return new Fixtures.InMemoryRepository(Fixtures.preparingLog(7));
    }

    @Bean
    @Primary
    Fixtures.CountingEngine testEngine() {
        return new Fixtures.CountingEngine();
    }

    @Bean
    @Primary
    Fixtures.ScriptedChecker testChecker() {
        return new Fixtures.ScriptedChecker();
    }

    @Bean
    @Primary
    Clock testClock() {
        return Fixtures.steppingClock();
    }
}
