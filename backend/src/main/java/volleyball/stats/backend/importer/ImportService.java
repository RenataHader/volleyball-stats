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

import java.util.HashSet;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ImportService {

    private static final Logger log =
            LoggerFactory.getLogger(ImportService.class);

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

                if (!newest && runs.isSeasonDone(season)) {
                    continue;
                }

                importSeason(season);
            }
        } catch (RuntimeException exception) {
            log.error("Import stopped unexpectedly", exception);
        } finally {
            running.set(false);
        }
    }

    private void importSeason(String season) {
        var run = runs.start(season);

        int created = 0;
        int updated = 0;
        int failed = 0;

        try {
            var selected = client.getTournaments(season)
                    .stream()
                    .filter(t -> policy.isSelected(t, season))
                    .toList();

            var tournamentIds = new HashSet<Integer>();
            var matchIds = new HashSet<Integer>();

            for (var tournament : selected) {
                if (!tournamentIds.add(tournament.no())) {
                    continue;
                }

                saveTournament(tournament);
                pause();

                var sourceMatches = client.getMatches(
                        tournament.no()
                );

                for (var match : sourceMatches) {
                    if (!policy.isFinished(match.status())) {
                        continue;
                    }

                    if (match.no() == null
                            || match.no() <= 0
                            || !tournament.no().equals(
                            match.noTournament())) {
                        failed++;

                        log.warn(
                                "Invalid match list item: tournament={}, match={}",
                                tournament.no(),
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
                                || !tournament.no().equals(
                                live.tournament().no())) {
                            throw new VisApiException(
                                    "Match belongs to a different tournament"
                            );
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
                                "Season {} tournament {} match {} failed",
                                season,
                                tournament.no(),
                                match.no(),
                                exception
                        );
                    }
                }
            }

            if (failed == 0) {
                runs.success(run, created, updated, null);
            } else {
                runs.fail(
                        run,
                        "Incomplete season: created=" + created
                                + ", updated=" + updated
                                + ", failed=" + failed
                );
            }

            log.info(
                    "Season {} processed: created={}, updated={}, failed={}",
                    season,
                    created,
                    updated,
                    failed
            );
        } catch (RuntimeException exception) {
            log.error("Season {} failed", season, exception);
            runs.fail(run, exception.getMessage());
        }
    }

    private void saveTournament(VisTournamentDto dto) {
        var existing = tournaments.findByFivbId(dto.no());

        if (existing.isPresent()) {
            var tournament = existing.get();
            tournamentMapper.updateFromVis(tournament, dto);
            tournaments.save(tournament);
        } else {
            tournaments.save(tournamentMapper.fromVis(dto));
        }
    }

    private void pause() {
        try {
            Thread.sleep(props.requestDelayMs());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Import interrupted; committed matches remain saved",
                    exception
            );
        }
    }
}