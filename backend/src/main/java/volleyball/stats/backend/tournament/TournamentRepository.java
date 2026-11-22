package volleyball.stats.backend.tournament;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface TournamentRepository extends JpaRepository<Tournament, Long> {
    Optional<Tournament> findByFivbId(Integer fivbId);

    @Query("""
    select t from Tournament t
    where (:season is null or t.season = :season)
      and (:gender is null or t.gender = :gender)
    order by t.startDate desc nulls last, t.id desc
    """)
    Page<Tournament> search(@Param("season") String season,
                            @Param("gender") TournamentGender gender,
                            Pageable pageable);
}
