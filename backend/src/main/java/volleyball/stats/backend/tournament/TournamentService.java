package volleyball.stats.backend.tournament;

import org.springframework.stereotype.Service;
import volleyball.stats.backend.exception.ResourceNotFoundException;

@Service
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final TournamentMapper tournamentMapper;

    public TournamentService(TournamentRepository tournamentRepository,
                             TournamentMapper tournamentMapper) {
        this.tournamentRepository = tournamentRepository;
        this.tournamentMapper = tournamentMapper;
    }

    public TournamentResponse getTournamentById(Long id){
        Tournament tournament = tournamentRepository.findById(id)
                .orElseThrow(()->
                        new ResourceNotFoundException("Tournament", id));
        return tournamentMapper.toResponse(tournament);
    }
}
