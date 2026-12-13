package io.github.markdechamps.arbiter.application;

import io.github.markdechamps.arbiter.domain.CorrectionLogEntry;
import io.github.markdechamps.arbiter.domain.PendingRound;
import io.github.markdechamps.arbiter.domain.ResultCode;
import io.github.markdechamps.arbiter.domain.TournamentId;
import io.github.markdechamps.fideswiss.standings.Standings;
import io.github.markdechamps.fideswiss.tournament.Board;
import io.github.markdechamps.fideswiss.tournament.BoardNumber;
import io.github.markdechamps.fideswiss.tournament.Name;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Outcome;
import io.github.markdechamps.fideswiss.tournament.Participant;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Profiles;
import io.github.markdechamps.fideswiss.tournament.Rating;
import io.github.markdechamps.fideswiss.tournament.RoundNumber;
import io.github.markdechamps.fideswiss.tournament.SwissPairingException;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import io.github.markdechamps.fideswiss.trf.TrfWriter;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** The arbiter's use cases: create, register, pair, enter and correct results, standings, TRF, log. */
public class RunTournament {

    public record BoardView(int number, String white, String black, String result) {}

    public record LogView(Instant at, int round, int board, String oldResult, String newResult) {}

    public record RoundView(int number, List<BoardView> boards, boolean laterRoundPaired) {}

    public record TournamentView(
            String name,
            List<Participant> participants,
            List<Integer> rounds,
            Optional<String> incompleteMessage,
            boolean canPair,
            boolean preparing) {}

    private final TournamentRepository repository;

    public RunTournament(TournamentRepository repository) {
        this.repository = repository;
    }

    public synchronized boolean exists(TournamentId id) {
        return repository.find(id).isPresent();
    }

    /** Starts running the listed tournament {@code id}, so the list and the run are one tournament. */
    public synchronized void create(TournamentId id, String name, int rounds) {
        Tournament tournament;
        try {
            tournament = Tournament.of(Profiles.individualSwiss(NumberOfRounds.of(rounds)), List.of());
        } catch (IllegalArgumentException | SwissPairingException e) {
            throw new RejectedException(e.getMessage());
        }
        repository.add(id, tournament);
        if (name != null && !name.isBlank()) {
            repository.rename(id, name.trim());
        }
    }

    public synchronized void addPlayer(TournamentId id, String name, int rating) {
        Tournament t = tournament(id);
        if (!t.rounds().isEmpty() || repository.pending(id).isPresent()) {
            throw new RejectedException("Players can only be registered before round 1 is paired.");
        }
        try {
            var players = new ArrayList<>(t.participants());
            players.add(Participant.of(
                    ParticipantId.of(Integer.toString(players.size() + 1)), Name.of(name), Rating.of(rating)));
            repository.replace(id, Tournament.of(t.settings(), players));
        } catch (IllegalArgumentException | SwissPairingException e) {
            throw new RejectedException(e.getMessage());
        }
    }

    public synchronized int pairNextRound(TournamentId id) {
        Tournament t = tournament(id);
        Optional<PendingRound> pending = repository.pending(id);
        if (pending.isPresent()) {
            throw new RejectedException(incomplete(pending.get()));
        }
        PendingRound next;
        try {
            next = new PendingRound(t.pairNextRound(), Map.of());
        } catch (SwissPairingException e) {
            throw new RejectedException(e.getMessage());
        }
        store(id, t, next);
        return next.number().value();
    }

    public synchronized TournamentView view(TournamentId id) {
        Tournament t = tournament(id);
        Optional<PendingRound> pending = repository.pending(id);
        List<Integer> rounds = new ArrayList<>();
        t.rounds().forEach(r -> rounds.add(r.number().value()));
        pending.ifPresent(p -> rounds.add(p.number().value()));
        boolean canPair = pending.isEmpty() && t.settings().numberOfRounds().includes(t.nextRound());
        return new TournamentView(
                repository.name(id),
                t.participants(),
                rounds,
                pending.map(RunTournament::incomplete),
                canPair,
                rounds.isEmpty());
    }

    public synchronized RoundView round(TournamentId id, int round) {
        Tournament t = tournament(id);
        Optional<PendingRound> pending = repository.pending(id);
        List<BoardView> boards = new ArrayList<>();
        if (round >= 1 && round <= t.rounds().size()) {
            for (Board b : t.rounds().get(round - 1).boards()) {
                boards.add(new BoardView(
                        b.number().value(), t.participant(b.white()).name().value(),
                        t.participant(b.black()).name().value(), ResultCode.display(b.outcome())));
            }
        } else if (pending.isPresent() && pending.get().number().value() == round) {
            pending.get().pairing().boards().forEach(b -> boards.add(new BoardView(
                    b.number().value(), t.participant(b.white()).name().value(),
                    t.participant(b.black()).name().value(),
                    show(pending.get().outcomes().get(b.number())))));
        } else {
            throw new NotFoundException("No round " + round);
        }
        boolean later = round < t.rounds().size() || pending.map(p -> p.number().value() > round).orElse(false);
        return new RoundView(round, boards, later);
    }

    public synchronized void enterResult(TournamentId id, int round, int board, String code) {
        Tournament t = tournament(id);
        Optional<PendingRound> pending = repository.pending(id);
        BoardNumber boardNumber = BoardNumber.of(board);
        RoundNumber roundNumber = RoundNumber.of(round);
        if (round >= 1 && round <= t.rounds().size()) {
            Board b = t.rounds().get(round - 1).board(boardNumber).orElseThrow(() -> new NotFoundException("No board"));
            Outcome outcome = parse(code);
            if (!outcome.equals(b.outcome())) {
                repository.replace(id, t.withCorrectedOutcome(roundNumber, b.white(), outcome));
                repository.appendLog(id, new CorrectionLogEntry(Instant.now(), roundNumber, boardNumber, b.outcome(), outcome));
            }
        } else if (pending.isPresent() && pending.get().number().equals(roundNumber)
                && pending.get().hasBoard(boardNumber)) {
            PendingRound p = pending.get();
            Outcome outcome = parse(code);
            Outcome old = p.outcomes().get(boardNumber);
            if (outcome.equals(old)) {
                return;
            }
            if (old != null) {
                repository.appendLog(id, new CorrectionLogEntry(Instant.now(), roundNumber, boardNumber, old, outcome));
            }
            store(id, t, p.with(boardNumber, outcome));
        } else {
            throw new NotFoundException("No such board");
        }
    }

    public Standings standings(TournamentId id) {
        return tournament(id).standings();
    }

    public String trf(TournamentId id) {
        return TrfWriter.write(tournament(id), TrfWriter.Options.named(repository.name(id)));
    }

    public List<LogView> log(TournamentId id) {
        tournament(id);
        return repository.log(id).stream()
                .map(e -> new LogView(
                        e.at(), e.round().value(), e.board().value(),
                        ResultCode.display(e.oldResult()), ResultCode.display(e.newResult())))
                .toList();
    }

    private static String show(Outcome outcome) {
        return outcome == null ? "" : ResultCode.display(outcome);
    }

    private void store(TournamentId id, Tournament t, PendingRound p) {
        if (p.isComplete()) {
            repository.replace(id, t.withRound(p.toRound()));
            repository.clearPending(id);
        } else {
            repository.setPending(id, p);
        }
    }

    private static Outcome parse(String code) {
        return ResultCode.parse(code).orElseThrow(() -> new UnknownResultCodeException(code));
    }

    private static String incomplete(PendingRound p) {
        return "Round " + p.number() + " is incomplete: " + p.boardsWithoutResult() + " board(s) without a result.";
    }

    private Tournament tournament(TournamentId id) {
        return repository.find(id).orElseThrow(() -> new NotFoundException("No tournament " + id.value()));
    }
}
