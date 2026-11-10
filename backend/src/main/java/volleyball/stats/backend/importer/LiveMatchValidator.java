package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.dto.VisLiveDto;

import java.util.HashMap;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class LiveMatchValidator {

    private final ImportPolicy policy;

    public void validate(VisLiveDto live, int expectedMatchNo, int expectedTournamentNo) {
        require(
                live != null
                        && live.match() != null
                        && live.tournament() != null,
                "Missing match or tournament"
        );

        require(Integer.valueOf(expectedMatchNo).equals(live.match().no()),
                "VIS returned a different match than requested"
        );

        require(Integer.valueOf(expectedTournamentNo).equals(live.tournament().no()),
                "Match belongs to a different tournament"
        );

        validateTournament(live);
        validateTeamsAndStatistics(live);
        validateSets(live);
    }

    private void validateTournament(VisLiveDto live) {
        var tournament = live.tournament();
        var details = tournament.volleyballTournament();

        require(tournament.no() != null && tournament.no() > 0,
                "Invalid tournament identifier"
        );

        require(details != null
                        && tournament.no().equals(details.no()),
                "Missing or mismatched tournament details"
        );

        require(Integer.valueOf(0).equals(details.gender())
                        || Integer.valueOf(1).equals(details.gender()),
                "Only men's and women's tournaments are supported"
        );

        require(details.startDate() == null
                        || details.endDate() == null
                        || !details.endDate().isBefore(details.startDate()),
                "Invalid tournament dates"
        );
    }

    private void validateTeamsAndStatistics(VisLiveDto live) {
        var match = live.match();

        require(match.no() != null && match.no() > 0,
                "Invalid match identifier"
        );

        require(policy.isFinished(match.status()), "Only completed matches are supported");

        require(match.noTeamA() != null
                        && match.noTeamA() > 0
                        && match.noTeamB() != null
                        && match.noTeamB() > 0
                        && !match.noTeamA().equals(match.noTeamB()),
                "Invalid match participants");

        require(match.volleyballMatch() != null
                        && match.no().equals(
                        match.volleyballMatch().no()),
                "Missing or mismatched match details");

        require(live.teams() != null && live.teams().size() == 2,
                "Expected exactly two teams");

        var teamIds = new HashSet<Integer>();
        var teamCodes = new HashSet<String>();
        var playerIds = new HashSet<Integer>();
        var registrationIds = new HashSet<Integer>();
        var rosterKeys = new HashSet<String>();

        for (var team : live.teams()) {
            require(team != null
                            && team.no() != null
                            && teamIds.add(team.no()),
                    "Invalid or duplicate team");

            require(team.no().equals(match.noTeamA())
                            || team.no().equals(match.noTeamB()),
                    "Team is not a match participant");

            require(team.code() != null
                            && team.code().matches("[A-Z]{3}")
                            && teamCodes.add(team.code()),
                    "Invalid or duplicate national team code");

            require(team.name() != null && !team.name().isBlank(),
                    "Missing team name");

            require(team.players() != null
                            && !team.players().isEmpty(),
                    "Missing match roster");

            for (var player : team.players()) {
                require(player != null
                                && player.volleyballPlayer() != null,
                        "Missing player details");

                var details = player.volleyballPlayer();

                require(player.no() != null
                                && player.no() > 0
                                && player.no().equals(details.noPlayer()),
                        "Invalid or mismatched player identifiers");

                require(details.no() != null && details.no() > 0,
                        "Invalid registration identifier");

                require(playerIds.add(player.no())
                                && registrationIds.add(details.no()),
                        "Duplicate player or registration");

                rosterKeys.add(key(team.no(), player.no()));
            }
        }

        require(match.playerStatistics() != null
                        && match.teamStatistics() != null,
                "Missing statistics section"
        );

        var playerStatisticsKeys = new HashSet<String>();

        for (var statistics : match.playerStatistics()) {
            require(statistics != null, "Missing player statistics record");

            validateCounters(statistics);

            String key = key(
                    statistics.noTeam(),
                    statistics.noPlayer()
            );

            require(rosterKeys.contains(key)
                            && playerStatisticsKeys.add(key),
                    "Duplicate or unmatched player statistics"
            );
        }

        require(playerStatisticsKeys.equals(rosterKeys),
                "Statistics do not cover the entire match roster"
        );

        var statisticsTeamIds = new HashSet<Integer>();

        for (var statistics : match.teamStatistics()) {
            require(statistics != null
                            && teamIds.contains(statistics.noTeam())
                            && statisticsTeamIds.add(statistics.noTeam()),
                    "Duplicate or unmatched team statistics"
            );

            validateCounters(statistics);
        }

        require(statisticsTeamIds.equals(teamIds),
                "Expected statistics for both teams"
        );
    }

    private void validateSets(VisLiveDto live) {
        require(live.sets() != null
                        && live.sets().size() >= 3
                        && live.sets().size() <= 5,
                "Expected three to five sets"
        );

        var setsByNumber = new HashMap<Integer, VisLiveDto.SetDto>();

        for (var set : live.sets()) {
            require(set != null
                            && set.no() != null
                            && setsByNumber.putIfAbsent(
                            set.no(), set) == null,
                    "Invalid or duplicate set number"
            );
        }

        int winsA = 0;
        int winsB = 0;
        long pointsA = 0;
        long pointsB = 0;

        for (int number = 1; number <= live.sets().size(); number++) {
            var set = setsByNumber.get(number);

            require(set != null, "Missing consecutive set number");

            require(winsA < 3 && winsB < 3,
                    "Set follows an already decided match"
            );

            require(set.pointsTeamA() != null
                            && set.pointsTeamB() != null
                            && set.pointsTeamA() >= 0
                            && set.pointsTeamB() >= 0,
                    "Invalid set points"
            );

            int high = Math.max(
                    set.pointsTeamA(), set.pointsTeamB());
            int low = Math.min(
                    set.pointsTeamA(), set.pointsTeamB());
            int target = number == 5 ? 15 : 25;

            require(high >= target
                            && high - low >= 2
                            && (high == target || high - low == 2),
                    "Invalid completed set score"
            );

            if (set.pointsTeamA() > set.pointsTeamB()) {
                winsA++;
            } else {
                winsB++;
            }

            pointsA += set.pointsTeamA();
            pointsB += set.pointsTeamB();
        }

        var match = live.match();

        require((winsA == 3 || winsB == 3)
                        && Integer.valueOf(winsA)
                        .equals(match.matchPointsA())
                        && Integer.valueOf(winsB)
                        .equals(match.matchPointsB()),
                "Set winners do not match the match result"
        );

        for (var statistics : match.teamStatistics()) {
            long expectedPoints =
                    statistics.noTeam().equals(match.noTeamA())
                            ? pointsA
                            : pointsB;

            require(statistics.teamTotalPoints() != null
                            && statistics.teamTotalPoints().longValue()
                            == expectedPoints,
                    "Team points do not match set points"
            );

            if (statistics.totalPoints() != null
                    && statistics.opponentErrors() != null) {
                require((long) statistics.totalPoints()
                                + statistics.opponentErrors()
                                == expectedPoints,
                        "Scored points plus opponent errors "
                                + "do not match set points"
                );
            }
        }
    }

    private void validateCounters(VisLiveDto.StatisticsDto statistics) {
        Integer[] counters = {
                statistics.totalPoints(),
                statistics.teamTotalPoints(),
                statistics.opponentErrors(),
                statistics.spikeTotalAttempts(),
                statistics.spikePoint(),
                statistics.spikeFault(),
                statistics.blockTotalAttempts(),
                statistics.blockPoint(),
                statistics.blockFault(),
                statistics.serveTotalAttempts(),
                statistics.servePoint(),
                statistics.serveFault(),
                statistics.receptionTotalAttempts(),
                statistics.receptionExcellent(),
                statistics.receptionFault(),
                statistics.digTotalAttempts(),
                statistics.digExcellent(),
                statistics.digFault()
        };

        for (Integer value : counters) {
            require(value == null || value >= 0,
                    "Statistics counter must not be negative"
            );
        }
    }

    private String key(Integer teamId, Integer playerId) {
        return teamId + ":" + playerId;
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new VisApiException(message);
        }
    }
}