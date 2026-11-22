package volleyball.stats.backend.match;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import volleyball.stats.backend.exception.ResourceNotFoundException;
import volleyball.stats.backend.set.MatchSet;
import volleyball.stats.backend.set.MatchSetRepository;
import volleyball.stats.backend.tournament.TournamentRepository;
import volleyball.stats.backend.tournamentteam.TeamRef;
import volleyball.stats.backend.tournamentteam.TournamentTeamRepository;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class MatchService {
    private final MatchRepository matchRepository;
    private final MatchSetRepository matchSetRepository;
    private final TournamentRepository tournamentRepository;
    private final TournamentTeamRepository tournamentTeamRepository;

    public List<MatchSummaryResponse> getTournamentMatches(Long tournamentId) {
        if (!tournamentRepository.existsById(tournamentId)) {
            throw new ResourceNotFoundException("Tournament", tournamentId);
        }

        var matches = matchRepository.findAllForTournament(tournamentId);
        if (matches.isEmpty()) {
            return List.of();
        }

        var teamIds = new HashSet<Long>();
        for (Match match : matches) {
            teamIds.add(match.getTournamentTeam1Id());
            teamIds.add(match.getTournamentTeam2Id());
        }

        var teams = findTeamRefs(teamIds);
        return matches.stream()
                .map(match -> new MatchSummaryResponse(
                        match.getId(),
                        match.getTournamentId(),
                        match.getMatchDate(),
                        match.getStatus(),
                        toSide(teams.get(match.getTournamentTeam1Id()), match.getTournamentTeam1Sets()),
                        toSide(teams.get(match.getTournamentTeam2Id()), match.getTournamentTeam2Sets())))
                .toList();
    }

    public MatchDetailResponse getMatchById(Long matchId) {
        var match = matchRepository.findById(matchId)
                .orElseThrow(() -> new ResourceNotFoundException("Match", matchId));

        var teams = findTeamRefs(List.of(
                match.getTournamentTeam1Id(), match.getTournamentTeam2Id()));

        var sets = matchSetRepository.findAllByMatchId(matchId).stream()
                .sorted(Comparator.comparing(MatchSet::getSetNumber))
                .map(set -> new MatchDetailResponse.SetScore(
                        set.getSetNumber(),
                        set.getTournamentTeam1Points(),
                        set.getTournamentTeam2Points()))
                .toList();

        return new MatchDetailResponse(
                match.getId(), match.getTournamentId(), match.getMatchDate(),
                match.getStatus(), match.getCity(), match.getVenue(),
                toSide(teams.get(match.getTournamentTeam1Id()), match.getTournamentTeam1Sets()),
                toSide(teams.get(match.getTournamentTeam2Id()), match.getTournamentTeam2Sets()),
                sets);
    }

    private Map<Long, TeamRef> findTeamRefs(Collection<Long> teamIds) {
        return tournamentTeamRepository.findTeamRefsByIds(teamIds).stream()
                .collect(Collectors.toMap(TeamRef::tournamentTeamId, Function.identity()));
    }

    private static MatchDetailResponse.Side toSide(TeamRef team, Integer setsWon) {
        return new MatchDetailResponse.Side(
                team.tournamentTeamId(), team.teamId(), team.name(), team.countryCode(), setsWon);
    }
}