package volleyball.stats.backend.importer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import volleyball.stats.backend.importrun.ImportRun;
import volleyball.stats.backend.importrun.ImportRunService;
import volleyball.stats.backend.importrun.ImportStatus;
import volleyball.stats.backend.match.MatchRepository;
import volleyball.stats.backend.tournament.Tournament;
import volleyball.stats.backend.tournament.TournamentMapper;
import volleyball.stats.backend.tournament.TournamentRepository;
import volleyball.stats.backend.tournament.TournamentStatus;
import volleyball.stats.backend.vis.VisClient;
import volleyball.stats.backend.vis.dto.VisMatchDto;
import volleyball.stats.backend.vis.dto.VisTournamentDto;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class ImportService {

    private static final Logger log = LoggerFactory.getLogger(ImportService.class);

    private final VisClient client;
    private final ImportPolicy policy;
    private final ImportProperties props;
    private final LiveMatchValidator validator;
    private final TournamentRepository tournaments;
    private final TournamentMapper tournamentMapper;
    private final MatchRepository matches;
    private final MatchPersistenceService matchPersistence;
    private final ImportRunService runs;
    private final Executor executor;

    private final AtomicBoolean running = new AtomicBoolean(false);

    private static final int MAX_FAILED_RUNS = 3;

    public ImportService(
            VisClient client,
            ImportPolicy policy,
            ImportProperties props,
            LiveMatchValidator validator,
            TournamentRepository tournaments,
            TournamentMapper tournamentMapper,
            MatchRepository matches,
            MatchPersistenceService matchPersistence,
            ImportRunService runs,
            @Qualifier("importExecutor") Executor executor
    ) {
        this.client = client;
        this.policy = policy;
        this.props = props;
        this.validator = validator;
        this.tournaments = tournaments;
        this.tournamentMapper = tournamentMapper;
        this.matches = matches;
        this.matchPersistence = matchPersistence;
        this.runs = runs;
        this.executor = executor;
    }

    /** @return false, jeśli import już trwa */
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
            int newest = props.effectiveNewestSeason();

            for (int year = newest; year >= props.oldestSeason(); year--) {
                if (Thread.currentThread().isInterrupted()) {
                    return;
                }
                importSeason(String.valueOf(year));
            }
        } catch (RuntimeException exception) {
            log.error("Import stopped unexpectedly", exception);
        } finally {
            running.set(false);
        }
    }

    private void importSeason(String season) {
        List<VisTournamentDto> catalog;

        try {
            catalog = client.getTournaments(season);
        } catch (RuntimeException exception) {
            log.error("Could not fetch tournament catalog for season {}", season, exception);
            return;
        }

        var seen = new HashSet<Integer>();

        for (var source : catalog) {
            if (Thread.currentThread().isInterrupted()) {
                return;
            }

            if (!policy.isSelected(source, season) || !seen.add(source.no())) {
                continue;
            }

            try {
                var existing = tournaments.findByFivbId(source.no());

                if (existing.isPresent() && isCompleted(existing.get())) {
                    log.info("Skipping completed tournament {} in season {}", source.no(), season);
                    continue;
                }

                importTournament(saveTournament(source, existing.orElse(null)));
            } catch (RuntimeException exception) {
                log.error("Could not process tournament {} in season {}", source.no(), season, exception);
            }
        }
    }

    private boolean isCompleted(Tournament tournament) {
        var status = tournament.getStatus();

        if (status != TournamentStatus.FINISHED && status != TournamentStatus.CANCELED) {
            return false;
        }

        var latest = runs.latest(tournament.getId());
        if (latest.isEmpty()) {
            return false;
        }

        if(status == TournamentStatus.CANCELED){
            return latest.get().getStatus() == ImportStatus.SUCCESS;
        }

        var deadline = tournament.getEndDate() == null ? null : correctionDeadline(tournament);

        if (deadline != null && !latest.get().getStartTime().toInstant().isAfter(deadline)) {
            return false;
        }

        if (latest.get().getStatus() == ImportStatus.SUCCESS) {
            return true;
        }

        // ostatni przebieg FAILED: poddaj się po MAX_FAILED_RUNS nieudanych próbach
        var since = deadline == null
                ? OffsetDateTime.ofInstant(Instant.EPOCH, ZoneOffset.UTC)
                : OffsetDateTime.ofInstant(deadline, ZoneOffset.UTC);

        return runs.failedRunsAfter(tournament.getId(), since) >= MAX_FAILED_RUNS;
    }

    private Instant correctionDeadline(Tournament tournament) {
        return tournament.getEndDate()
                .plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .plus(props.correctionWindow());
    }

    private void importTournament(Tournament tournament) {
        int tournamentNo = tournament.getFivbId();
        ImportRun run = runs.start(tournament.getId());
        var counters = new Counters();

        try {
            pause();

            var sourceMatches = client.getMatches(tournamentNo);

            var settled = matches.findSettledFivbIds(
                    tournament.getId(),
                    OffsetDateTime.now().minus(props.correctionWindow()));

            var seen = new HashSet<Integer>();

            for (var match : sourceMatches) {
                if (!policy.isFinished(match.status())) {
                    continue;
                }

                if (!isValidListItem(match, tournamentNo)) {
                    counters.failed++;
                    log.warn("Invalid match list item: tournament={}, match={}", tournamentNo, match.no());
                    continue;
                }

                if (!seen.add(match.no())) {
                    continue;
                }

                if (settled.contains(match.no())) {
                    counters.skipped++;
                    continue;
                }

                importMatch(tournamentNo, match.no(), counters);
            }

            if (counters.failed == 0) {
                runs.success(run, counters.created, counters.updated);
            } else {
                runs.fail(run, counters.created, counters.updated, counters.failed,
                        "Incomplete tournament: failed matches=" + counters.failed);
            }

            log.info("Tournament {} processed: created={}, updated={}, skipped={}, failed={}, withoutStatistics={}, inconsistent={}",
                    tournamentNo, counters.created, counters.updated, counters.skipped, counters.failed,
                    counters.withoutStatistics, counters.inconsistent);
        } catch (RuntimeException exception) {
            log.error("Tournament {} import failed", tournamentNo, exception);
            runs.fail(run, counters.created, counters.updated, counters.failed, exception.getMessage());
        }
    }

    private void importMatch(int tournamentNo, int matchNo, Counters counters) {
        pause();

        try {
            var live = client.getLive(matchNo);

            validator.validate(live, matchNo, tournamentNo);            // krytyczna: błąd = odrzucenie meczu

            var structural = validator.structuralStatisticsProblem(live);

            if (structural.isPresent()) {
                counters.withoutStatistics++;
                log.warn("Tournament {} match {} saved WITHOUT statistics: {}",
                        tournamentNo, matchNo, structural.get());
            } else {
                validator.totalsProblem(live).ifPresent(problem -> {
                    counters.inconsistent++;
                    log.warn("Tournament {} match {} statistics differ from set scores: {}",
                            tournamentNo, matchNo, problem);
                });
            }

            if (matchPersistence.save(live, structural.isEmpty()).matchCreated()) {
                counters.created++;
            } else {
                counters.updated++;
            }
        } catch (RuntimeException exception) {
            if (Thread.currentThread().isInterrupted()) {
                throw exception;
            }

            counters.failed++;
            log.warn("Tournament {} match {} failed", tournamentNo, matchNo, exception);
        }
    }

    private boolean isValidListItem(VisMatchDto match, int tournamentNo) {
        return match.no() != null
                && match.no() > 0
                && Integer.valueOf(tournamentNo).equals(match.noTournament());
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

    private static final class Counters {
        int created;
        int updated;
        int skipped;
        int failed;
        int withoutStatistics;
        int inconsistent;
    }
}