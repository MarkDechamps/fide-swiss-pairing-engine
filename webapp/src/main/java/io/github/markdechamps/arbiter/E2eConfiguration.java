package io.github.markdechamps.arbiter;

import io.github.markdechamps.arbiter.adapter.persistence.InMemoryTournamentRepository;
import io.github.markdechamps.arbiter.application.TournamentRepository;
import io.github.markdechamps.arbiter.domain.TournamentLog;
import io.github.markdechamps.fideswiss.tournament.Name;
import io.github.markdechamps.fideswiss.tournament.NumberOfRounds;
import io.github.markdechamps.fideswiss.tournament.Participant;
import io.github.markdechamps.fideswiss.tournament.ParticipantId;
import io.github.markdechamps.fideswiss.tournament.Rating;
import io.github.markdechamps.fideswiss.tournament.Tournament;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/** For the end-to-end test: a Preparing Tournament with a fixed field of eight players. */
@Configuration
@Profile("e2e")
class E2eConfiguration {
    @Bean
    TournamentRepository tournamentRepository() {
        List<Participant> field = IntStream.rangeClosed(1, 8)
                .mapToObj(n -> Participant.of(ParticipantId.of("p" + n), Name.of("Player " + n), Rating.of(2200 - 50 * n)))
                .toList();
        return new InMemoryTournamentRepository(TournamentLog.startingFrom(Tournament.of(field, NumberOfRounds.of(5))));
    }
}
