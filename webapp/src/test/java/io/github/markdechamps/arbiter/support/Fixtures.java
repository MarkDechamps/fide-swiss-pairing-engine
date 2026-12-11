package io.github.markdechamps.arbiter.support;

import io.github.markdechamps.arbiter.application.PairingChecker;
import io.github.markdechamps.arbiter.application.PairingEngine;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.pairing.PairingCheck;
import io.github.markdechamps.fideswiss.pairing.ProposedPairing;
import io.github.markdechamps.fideswiss.pairing.RoundPairing;
import io.github.markdechamps.fideswiss.pairing.Violation;
import io.github.markdechamps.fideswiss.tournament.Name;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Participant;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Rating;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.IntStream;

/** Test doubles and builders shared by the application and web tests. */
public final class Fixtures {
    private Fixtures() {}

    public static final Instant START = Instant.parse("2026-03-01T09:00:00Z");

    public static ParticipantId id(int n) {
        return ParticipantId.of("p" + n);
    }

    /** A Preparing tournament with the given number of registered players, rated from high to low. */
    public static Tournament tournamentOf(int players) {
        List<Participant> field = IntStream.rangeClosed(1, players)
                .mapToObj(n -> Participant.of(id(n), Name.of("Player " + n), Rating.of(2200 - 50 * n)))
                .toList();
        return Tournament.of(field, NumberOfRounds.of(5));
    }

    public static TournamentLog preparingLog(int players) {
        return TournamentLog.startingFrom(tournamentOf(players));
    }

    public static PairingCheck legal() {
        return new PairingCheck(List.of(), Optional.empty(), List.of());
    }

    public static PairingCheck illegal() {
        return new PairingCheck(
                List.of(Violation.of("C.04.3 A.1", "Two players must not play each other twice", id(1), id(2))),
                Optional.empty(),
                List.of());
    }

    /** A clock that moves one second forward each time it is read. */
    public static Clock steppingClock() {
        AtomicInteger seconds = new AtomicInteger();
        return new Clock() {
            @Override
            public java.time.ZoneId getZone() {
                return ZoneOffset.UTC;
            }

            @Override
            public Clock withZone(java.time.ZoneId zone) {
                return this;
            }

            @Override
            public Instant instant() {
                return START.plusSeconds(seconds.getAndIncrement());
            }
        };
    }

    /** The library's own pairing, counting how often it is asked. */
    public static final class CountingEngine implements PairingEngine {
        private final AtomicInteger calls = new AtomicInteger();

        private volatile String refusal;

        public void refuseWith(String message) {
            this.refusal = message;
        }

        @Override
        public RoundPairing pair(Tournament tournament) {
            calls.incrementAndGet();
            if (refusal != null) {
                throw new io.github.markdechamps.fideswiss.tournament.InvalidTournamentException(
                        io.github.markdechamps.fideswiss.tournament.Problem.of(refusal));
            }
            return tournament.pairNextRound();
        }

        public int calls() {
            return calls.get();
        }

        public void reset() {
            calls.set(0);
            refusal = null;
        }
    }

    /** An engine that refuses to pair, as the library does when no legal pairing exists. */
    public static PairingEngine refusingEngine(String message) {
        return tournament -> {
            throw new io.github.markdechamps.fideswiss.tournament.InvalidTournamentException(
                    io.github.markdechamps.fideswiss.tournament.Problem.of(message));
        };
    }

    /** A checker that returns a configured result and records what it was asked. */
    public static final class ScriptedChecker implements PairingChecker {
        private PairingCheck next = legal();
        private final List<ProposedPairing> asked = new java.util.ArrayList<>();

        public void reset() {
            next = legal();
            asked.clear();
        }

        public ScriptedChecker answering(PairingCheck check) {
            this.next = check;
            return this;
        }

        @Override
        public PairingCheck check(Tournament tournament, ProposedPairing proposed) {
            asked.add(proposed);
            return next;
        }

        public List<ProposedPairing> asked() {
            return asked;
        }
    }

    public static final class InMemoryRepository implements TournamentRepository {
        private TournamentLog log;

        public InMemoryRepository(TournamentLog log) {
            this.log = log;
        }

        @Override
        public TournamentLog load() {
            return log;
        }

        @Override
        public void save(TournamentLog log) {
            this.log = log;
        }
    }
}
