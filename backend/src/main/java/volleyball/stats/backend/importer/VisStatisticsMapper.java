package volleyball.stats.backend.importer;

import volleyball.stats.backend.statistics.StatCounters;
import volleyball.stats.backend.vis.dto.VisLiveDto.StatisticsDto;

/** Przepisuje rekord statystyk z FIVB na wspólne liczniki zapisywane w bazie. */
final class VisStatisticsMapper {

    private VisStatisticsMapper() {
    }

    /**
     * @param points punkty zapisane w liczniku: dla zawodnika {@code totalPoints}, dla drużyny
     *               w meczu {@code teamTotalPoints}; wybiera je wywołujący
     */
    static StatCounters counters(StatisticsDto source, Integer points) {
        return StatCounters.builder()
                .points(points)
                .attackAttempts(source.spikeTotalAttempts())
                .attackPoints(source.spikePoint())
                .attackErrors(source.spikeFault())
                .blockAttempts(source.blockTotalAttempts())
                .blockPoints(source.blockPoint())
                .blockErrors(source.blockFault())
                .serveAttempts(source.serveTotalAttempts())
                .aces(source.servePoint())
                .serveErrors(source.serveFault())
                .receptionAttempts(source.receptionTotalAttempts())
                .receptionExcellent(source.receptionExcellent())
                .receptionErrors(source.receptionFault())
                .digAttempts(source.digTotalAttempts())
                .digExcellent(source.digExcellent())
                .digErrors(source.digFault())
                .build();
    }

    /** Statystyki seta: kolumna punktów jest NOT NULL, więc brak oznacza 0. */
    static StatCounters setCounters(StatisticsDto source) {
        return counters(source, source.totalPoints() == null ? 0 : source.totalPoints());
    }
}
