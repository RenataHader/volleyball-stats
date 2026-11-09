package volleyball.stats.backend.importer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import volleyball.stats.backend.importrun.ImportRunService;
import volleyball.stats.backend.tournament.TournamentMapper;
import volleyball.stats.backend.tournament.TournamentRepository;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.VisClient;
import volleyball.stats.backend.vis.dto.VisTournamentDto;
import volleyball.stats.backend.tournament.Tournament;

import java.util.List;
import java.util.HashSet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ImportService {

    private static final Logger log = LoggerFactory.getLogger(ImportService.class);

    private final VisClient client;
    private final ImportPolicy policy;
    private final ImportProperties props;
    private final TournamentRepository tournaments;
    private final TournamentMapper tournamentMapper;
    private final MatchPersistenceService matchPersistence;
    private final ImportRunService runs;
    private final Executor executor;

    private final AtomicBoolean running = new AtomicBoolean(false);

    public ImportService(
            VisClient client,
            ImportPolicy policy,
            ImportProperties props,
            TournamentRepository tournaments,
            TournamentMapper tournamentMapper,
            MatchPersistenceService matchPersistence,
            ImportRunService runs,
            @Qualifier("importExecutor") Executor executor
    ) {
        this.client = client;
        this.policy = policy;
        this.props = props;
        this.tournaments = tournaments;
        this.tournamentMapper = tournamentMapper;
        this.matchPersistence = matchPersistence;
        this.runs = runs;
        this.executor = executor;
    }

    public boolean start() {
        if (!running.compareAndSet(false, true)) {
            return false;
        }

        try {
            executor.execute(this::importAll);
            return true;
        } catch (RuntimeException exception) {
            running.set(false);
            throw exception;
        }
    }

    private void importAll() {
        try {
            runs.failStaleRuns();

            for (int year = props.newestSeason();
                 year >= props.oldestSeason();
                 year--) {

                if (Thread.currentThread().isInterrupted()) {
                    return;
                }

                String season = String.valueOf(year);
                boolean newest = year == props.newestSeason();

                importSeason(season, newest);
            }
        } catch (RuntimeException exception) {
            log.error("Import stopped unexpectedly", exception);
        } finally {
            running.set(false);
        }
    }

    private void importSeason(String season, boolean newest) {
        List<VisTournamentDto> catalog;

        try {
            catalog = client.getTournaments(season);
        } catch (RuntimeException exception) {
            log.error("Could not fetch tournament catalog for season {}", season, exception);
            return;
        }

        var tournamentIds = new HashSet<Integer>();

        for (var source : catalog) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            if (!policy.isSelected(source, season)
                    || !tournamentIds.add(source.no())) {
                continue;
            }

            try {
                var existing = tournaments.findByFivbId(source.no());

                if (!newest && existing.isPresent()
                        && runs.isTournamentDone(existing.get().getId())) {
                    log.info("Skipping completed tournament {} in season {}", source.no(), season);
                    continue;
                }

                Tournament saved = saveTournament(source, existing.orElse(null));
                importTournament(saved.getId(), source.no());
            } catch (RuntimeException exception) {
                log.error(
                        "Could not process tournament {} in season {}",
                        source.no(),
                        season,
                        exception
                );
            }
        }
    }

    private void importTournament(Long tournamentId, int tournamentNo) {
        var run = runs.start(tournamentId);

        int created = 0;
        int updated = 0;
        int failed = 0;

        try {
            pause();
            var sourceMatches = client.getMatches(tournamentNo);
            var matchIds = new HashSet<Integer>();

            for (var match : sourceMatches) {
                if (!policy.isFinished(match.status())) {
                    continue;
                }

                if (match.no() == null
                        || match.no() <= 0
                        || !Integer.valueOf(tournamentNo).equals(match.noTournament())) {
                    failed++;
                    log.warn(
                            "Invalid match list item: tournament={}, match={}",
                            tournamentNo,
                            match.no()
                    );
                    continue;
                }

                if (!matchIds.add(match.no())) {
                    continue;
                }

                pause();

                try {
                    var live = client.getLive(match.no());

                    if (live.tournament() == null
                            || !Integer.valueOf(tournamentNo).equals(live.tournament().no())) {
                        throw new VisApiException("Match belongs to a different tournament");
                    }

                    var result = matchPersistence.save(live);

                    if (result.matchCreated()) {
                        created++;
                    } else {
                        updated++;
                    }
                } catch (RuntimeException exception) {
                    if (Thread.currentThread().isInterrupted()) {
                        throw exception;
                    }

                    failed++;
                    log.warn(
                            "Tournament {} match {} failed",
                            tournamentNo,
                            match.no(),
                            exception
                    );
                }
            }

            if (failed == 0) {
                runs.success(run, created, updated, null);
            } else {
                runs.fail(
                        run,
                        created,
                        updated,
                        failed,
                        "Incomplete tournament: failed matches=" + failed
                );
            }

            log.info(
                    "Tournament {} processed: created={}, updated={}, failed={}",
                    tournamentNo,
                    created,
                    updated,
                    failed
            );
        } catch (RuntimeException exception) {
            log.error("Tournament {} import failed", tournamentNo, exception);
            runs.fail(run, created, updated, failed, exception.getMessage());
        }
    }

    private Tournament saveTournament(VisTournamentDto source, Tournament existing) {
        if (existing == null) {
            return tournaments.save(tournamentMapper.fromVis(source));
        }

        tournamentMapper.updateFromVis(existing, source);
        return tournaments.save(existing);
    }

    private void pause() {
        try {
            Thread.sleep(props.requestDelayMs());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException("Import interrupted; committed matches remain saved", exception);
        }
    }
}