package volleyball.stats.backend.statistics;

import org.springframework.format.annotation.DateTimeFormat;
import volleyball.stats.backend.team.TeamGender;
import volleyball.stats.backend.tournamentroster.PlayerPosition;

import java.time.LocalDate;

public record StatisticsFilter(
        Long tournamentId,
        Long teamId,
        TeamGender gender,
        PlayerPosition position,
        Long opponentTeamId,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
        Integer minAttackAttempts,
        Long playerId,
        Long matchId,
        String search
) {}