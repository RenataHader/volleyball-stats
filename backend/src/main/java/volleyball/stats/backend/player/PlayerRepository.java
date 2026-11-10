package volleyball.stats.backend.player;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface PlayerRepository extends JpaRepository<Player, Long> {

    List<Player> findAllByFivbIdIn(Collection<Integer> fivbIds);
}