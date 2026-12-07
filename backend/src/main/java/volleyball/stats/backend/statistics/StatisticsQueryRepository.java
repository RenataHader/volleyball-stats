package volleyball.stats.backend.statistics;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import volleyball.stats.backend.tournamentroster.PlayerPosition;
import volleyball.stats.backend.exception.ResourceNotFoundException;
import volleyball.stats.backend.player.Player;
import volleyball.stats.backend.team.TeamGender;
import volleyball.stats.backend.tournamentroster.TournamentRoster;

import java.time.ZoneId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
public class StatisticsQueryRepository {

    // Kolumny SUM budowane z pól StatTotals, więc kolejność w wyniku zawsze pasuje do StatTotals.fromRow.
    private static final String SUMS = StatTotals.FIELDS.stream()
            .map(field -> "coalesce(sum(s.counters." + field + "), 0L)")
            .collect(Collectors.joining(",\n"));

    private static final String PLAYER_FROM = """
        from PlayerMatchStatistics s
        join Match m on m.id = s.matchId
        join TournamentRoster roster on roster.id = s.tournamentRosterId
        join Player player on player.id = roster.playerId
        join TournamentTeam tt on tt.id = s.tournamentTeamId
        join Team team on team.id = tt.teamId
        """;

    private static final String PLAYER_ACTIVITY = """
        where (coalesce(s.counters.points, 0) + coalesce(s.counters.attackAttempts, 0)
             + coalesce(s.counters.serveAttempts, 0) + coalesce(s.counters.receptionAttempts, 0)
             + coalesce(s.counters.digAttempts, 0)) > 0
        """;

    // Przeciwnik = druga drużyna meczu (wskazana przez reprezentację, także w innych turniejach).
    private static final String OPPONENT = """
            ((m.tournamentTeam1Id = tt.id and m.tournamentTeam2Id in
                (select o.id from TournamentTeam o where o.teamId = :opponentTeamId))
             or (m.tournamentTeam2Id = tt.id and m.tournamentTeam1Id in
                (select o.id from TournamentTeam o where o.teamId = :opponentTeamId)))""";

    private final EntityManager em;
    /** Strefa, w której użytkownik podaje daty filtrów (app.zone). */
    private final ZoneId zone;

    public StatisticsQueryRepository(EntityManager em, @Value("${app.zone:Europe/Warsaw}") ZoneId zone) {
        this.em = em;
        this.zone = zone;
    }

    public List<PlayerTotalsRow> playerTotals(StatisticsFilter f) {
        var j = new Jpql("""
        select player.id, player.name, player.surname,
               team.id, team.name, team.countryCode,
               max(roster.position), count(s.id),
               %s
        """.formatted(SUMS) + PLAYER_FROM + PLAYER_ACTIVITY);

        applyCommon(j, f);

        j.and("player.id = :playerId", "playerId", f.playerId());

        var like = likePattern(f.search());
        if (like != null) {
            j.and("(lower(player.surname) like :search or lower(player.name) like :search"
                            + " or lower(concat(player.name, ' ', player.surname)) like :search"
                            + " or lower(concat(player.surname, ' ', player.name)) like :search)",
                    "search", like);
        }

        if (f.position() != null) {
            if (f.position() == PlayerPosition.UNKNOWN) {
                j.and("(roster.position is null or roster.position not in ('1', '2', '3', '4', '6'))");
            } else {
                j.and("roster.position = :positionCode", "positionCode", f.position().visCode());
            }
        }

        j.append("group by player.id, player.name, player.surname, team.id, team.name, team.countryCode");
        if (f.minAttackAttempts() != null && f.minAttackAttempts() > 0) {
            j.append("having coalesce(sum(s.counters.attackAttempts), 0L) >= :minAttackAttempts");
            j.param("minAttackAttempts", f.minAttackAttempts().longValue());
        }

        return execute(Object[].class, j).stream()
                .map(r -> new PlayerTotalsRow(
                        (Long) r[0], (String) r[1], (String) r[2],
                        (Long) r[3], (String) r[4], (String) r[5],
                        (String) r[6], (Long) r[7],
                        StatTotals.fromRow(r, 8)))
                .toList();
    }

    public List<PlayerTournamentMatchRow> playerTournamentMatches(
            Long playerId, Long tournamentId, Long teamId
    ) {
        var j = new Jpql("""
            select new volleyball.stats.backend.statistics.PlayerTournamentMatchRow(
                m.id,
                m.matchDate,
                opponent.name,
                coalesce(sum(s.counters.points), 0L),
                coalesce(sum(s.counters.attackPoints), 0L),
                coalesce(sum(s.counters.attackAttempts), 0L),
                coalesce(sum(s.counters.blockPoints), 0L),
                coalesce(sum(s.counters.aces), 0L))
            """ + PLAYER_FROM + """
            left join TournamentTeam opponentEntry on opponentEntry.id = case
                when m.tournamentTeam1Id = tt.id then m.tournamentTeam2Id
                when m.tournamentTeam2Id = tt.id then m.tournamentTeam1Id
                else null
            end
            left join Team opponent on opponent.id = opponentEntry.teamId
            """ + PLAYER_ACTIVITY);

        j.and("player.id = :playerId", "playerId", playerId);
        j.and("tt.tournamentId = :tournamentId", "tournamentId", tournamentId);
        j.and("team.id = :teamId", "teamId", teamId);
        j.append("group by m.id, m.matchDate, opponent.name");
        j.append("order by m.matchDate desc nulls last, m.id desc");

        return execute(PlayerTournamentMatchRow.class, j);
    }

    public List<TeamTotalsRow> teamTotals(StatisticsFilter f) {
        var j = new Jpql("""
                select team.id, team.name, team.countryCode, team.gender,
                    count(m.id),
                    coalesce(sum(case
                        when (m.tournamentTeam1Id = tt.id and m.tournamentTeam1Sets > m.tournamentTeam2Sets)
                          or (m.tournamentTeam2Id = tt.id and m.tournamentTeam2Sets > m.tournamentTeam1Sets)
                        then 1 else 0 end), 0L),
                    coalesce(sum(case
                        when (m.tournamentTeam1Id = tt.id and m.tournamentTeam1Sets < m.tournamentTeam2Sets)
                          or (m.tournamentTeam2Id = tt.id and m.tournamentTeam2Sets < m.tournamentTeam1Sets)
                        then 1 else 0 end), 0L),
                    coalesce(sum(case when m.tournamentTeam1Id = tt.id
                        then coalesce(m.tournamentTeam1Sets, 0)
                        else coalesce(m.tournamentTeam2Sets, 0) end), 0L),
                    coalesce(sum(case when m.tournamentTeam1Id = tt.id
                        then coalesce(m.tournamentTeam2Sets, 0)
                        else coalesce(m.tournamentTeam1Sets, 0) end), 0L),
                    coalesce(sum(s.opponentErrorPoints), 0L),
                    %s
                from TournamentTeam tt
                           join Team team on team.id = tt.teamId
                           join Match m on (m.tournamentTeam1Id = tt.id or m.tournamentTeam2Id = tt.id)
                           left join TeamMatchStatistics s
                               on s.matchId = m.id and s.tournamentTeamId = tt.id
                           where m.tournamentTeam1Sets is not null
                             and m.tournamentTeam2Sets is not null
                             and m.tournamentTeam1Sets <> m.tournamentTeam2Sets
                """.formatted(SUMS));

        applyCommon(j, f);

        var like = likePattern(f.search());
        if (like != null) {
            j.and("lower(team.name) like :search", "search", like);
        }

        j.append("group by team.id, team.name, team.countryCode, team.gender");

        return execute(Object[].class, j).stream()
                .map(r -> new TeamTotalsRow(
                        (Long) r[0], (String) r[1], (String) r[2], (TeamGender) r[3],
                        (Long) r[4], (Long) r[5], (Long) r[6], (Long) r[7], (Long) r[8],
                        (Long) r[9],
                        StatTotals.fromRow(r, 10)))
                .toList();
    }

    public PlayerBioResponse playerBio(Long playerId, Long tournamentId, Long teamId) {
        var player = em.find(Player.class, playerId);
        if (player == null) {
            throw new ResourceNotFoundException("Player", playerId);
        }

        TournamentRoster roster = null;

        if (tournamentId != null) {
            var j = new Jpql("""
                select roster
                from TournamentRoster roster
                join TournamentTeam tt on tt.id = roster.tournamentTeamId
                where roster.playerId = :playerId
                  and tt.tournamentId = :tournamentId
                """);

            j.param("playerId", playerId);
            j.param("tournamentId", tournamentId);
            j.and("tt.teamId = :teamId", "teamId", teamId);
            j.append("order by roster.id desc");

            roster = execute(TournamentRoster.class, j, 1).stream().findFirst().orElse(null);
        }

        return new PlayerBioResponse(
                player.getBirthDate(),
                roster == null ? null : roster.getHeight(),
                roster == null ? null : roster.getShirtNumber()
        );
    }

    private void applyCommon(Jpql j, StatisticsFilter f) {
        j.and("tt.tournamentId = :tournamentId", "tournamentId", f.tournamentId());
        j.and("team.id = :teamId", "teamId", f.teamId());
        j.and("team.gender = :gender", "gender", f.gender());
        j.and("m.id = :matchId", "matchId", f.matchId());
        if (f.from() != null) {
            j.and("m.matchDate >= :dateFrom", "dateFrom",
                    f.from().atStartOfDay(zone).toOffsetDateTime());
        }
        if (f.to() != null) {
            j.and("m.matchDate < :dateTo", "dateTo",
                    f.to().plusDays(1).atStartOfDay(zone).toOffsetDateTime());
        }
        if (f.opponentTeamId() != null) {
            j.and(OPPONENT, "opponentTeamId", f.opponentTeamId());
        }
    }

    private static String likePattern(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        var escaped = search.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    private <T> List<T> execute(Class<T> type, Jpql j) {
        return execute(type, j, 0);
    }

    /** @param maxResults 0 = bez limitu */
    private <T> List<T> execute(Class<T> type, Jpql j, int maxResults) {
        TypedQuery<T> query = em.createQuery(j.text.toString(), type);
        j.params.forEach((name, value) -> query.setParameter(name, value));
        if (maxResults > 0) {
            query.setMaxResults(maxResults);
        }
        return query.getResultList();
    }

    /** Składanie zapytania: warunek trafia do niego tylko wtedy, gdy filtr został podany. */
    private static final class Jpql {
        private final StringBuilder text;
        private final Map<String, Object> params = new LinkedHashMap<>();

        Jpql(String base) {
            this.text = new StringBuilder(base);
        }

        Jpql and(String clause) {
            text.append(" and ").append(clause);
            return this;
        }

        Jpql and(String clause, String name, Object value) {
            if (value != null) {
                text.append(" and ").append(clause);
                params.put(name, value);
            }
            return this;
        }

        Jpql append(String part) {
            text.append(' ').append(part);
            return this;
        }

        Jpql param(String name, Object value) {
            params.put(name, value);
            return this;
        }
    }
}