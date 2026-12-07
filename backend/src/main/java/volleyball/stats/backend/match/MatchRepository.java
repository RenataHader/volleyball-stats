package volleyball.stats.backend.match;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface MatchRepository extends JpaRepository<Match, Long> {

    Optional<Match> findByFivbId(Integer fivbId);

    @Query("select m.fivbId from Match m where m.tournamentId = :tournamentId and m.matchDate < :before")
    Set<Integer> findSettledFivbIds(@Param("tournamentId") Long tournamentId,
                                    @Param("before") OffsetDateTime before);

    @Query("""
        select m from Match m
        where m.tournamentId = :tournamentId
        order by m.matchDate desc nulls last, m.id desc
        """)
    List<Match> findAllForTournament(@Param("tournamentId") Long tournamentId);
}