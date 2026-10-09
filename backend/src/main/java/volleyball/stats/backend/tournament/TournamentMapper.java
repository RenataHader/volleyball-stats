package volleyball.stats.backend.tournament;

import org.springframework.stereotype.Component;

@Component
public class TournamentMapper {

    public TournamentResponse toResponse(Tournament tournament){
        return new TournamentResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getSeason(),
                tournament.getGender(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getStatus()
        );
    }
}
