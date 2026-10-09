package volleyball.stats.backend.tournament;

import java.time.LocalDate;

public record TournamentResponse(Long id,
                                 String name,
                                 String season,
                                 TournamentGender gender,
                                 LocalDate startDate,
                                 LocalDate endDate,
                                 TournamentStatus status) {
}
