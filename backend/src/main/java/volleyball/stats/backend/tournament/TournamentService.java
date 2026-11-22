package volleyball.stats.backend.tournament;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.stereotype.Service;
import volleyball.stats.backend.exception.ResourceNotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TournamentService {

    private final TournamentRepository tournamentRepository;
    private final TournamentMapper tournamentMapper;

    public TournamentResponse getTournamentById(Long id){
        Tournament tournament = tournamentRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Tournament", id));
        return tournamentMapper.toResponse(tournament);
    }

    public PagedModel<TournamentResponse> search(String season, TournamentGender gender, Pageable pageable) {
        var page = PageRequest.of(pageable.getPageNumber(), Math.min(pageable.getPageSize(), 100));
        return new PagedModel<>(tournamentRepository.search(season, gender, page)
                .map(tournamentMapper::toResponse));
    }
}
