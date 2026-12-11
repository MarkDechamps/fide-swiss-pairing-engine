package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.Acknowledgement;
import io.github.markdechamps.arbiter.domain.Adjustment;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.arbiter.support.Fixtures;
import io.github.markdechamps.arbiter.support.Fixtures.CountingEngine;
import io.github.markdechamps.arbiter.support.Fixtures.InMemoryRepository;
import io.github.markdechamps.arbiter.support.Fixtures.ScriptedChecker;
import java.time.Clock;

/** Wires every use case over one repository, like the running app does. */
final class Scenario {
    final InMemoryRepository repository;
    final CountingEngine engine = new CountingEngine();
    final ScriptedChecker checker = new ScriptedChecker();
    final Clock clock = Fixtures.steppingClock();
    final RequestPairing request;
    final AdjustProposedRound adjust;
    final PublishRound publish;
    final UnpublishRound unpublish;
    final RepairRound repair;
    final ChangeSettings settings;

    Scenario(int players) {
        this(Fixtures.preparingLog(players));
    }

    Scenario(TournamentLog log) {
        repository = new InMemoryRepository(log);
        request = new RequestPairing(repository, engine, clock);
        adjust = new AdjustProposedRound(repository, checker, clock);
        publish = new PublishRound(repository, clock);
        unpublish = new UnpublishRound(repository, clock);
        repair = new RepairRound(repository, engine, clock);
        settings = new ChangeSettings(repository);
    }

    TournamentLog log() {
        return repository.load();
    }

    io.github.markdechamps.fideswiss.pairing.ProposedPairing proposal() {
        org.assertj.core.api.Assertions.assertThat(log().currentPairing()).as("a proposal exists").isPresent();
        return log().currentPairing().orElseThrow();
    }

    AdjustmentResult adjust(Adjustment adjustment) {
        return adjust.execute(adjustment, new Acknowledgement(false, ""));
    }
}
