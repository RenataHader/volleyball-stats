package volleyball.stats.backend.tournament;

import org.springframework.stereotype.Component;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.dto.VisTournamentDto;

@Component
public class TournamentMapper {

    public Tournament fromVis(VisTournamentDto dto) {
        validate(dto);
        return new Tournament(dto.name(), dto.season(),
                TournamentGender.fromVisCode(dto.gender()),
                dto.startDate(), dto.endDate(),
                TournamentStatus.fromVisCode(dto.status()), dto.no());
    }

    public void updateFromVis(Tournament t, VisTournamentDto dto) {
        validate(dto);
        if (!t.getFivbId().equals(dto.no()))
            throw new VisApiException("Tournament external ID mismatch");

        var start = dto.startDate() != null ? dto.startDate() : t.getStartDate();
        var end   = dto.endDate()   != null ? dto.endDate()   : t.getEndDate();

        validateDates(start, end);
        t.update(hasText(dto.name()) ? dto.name().strip() : t.getName(),
                hasText(dto.season()) ? dto.season().strip() : t.getSeason(),
                dto.gender() != null ? TournamentGender.fromVisCode(dto.gender()) : t.getGender(),
                start, end,
                dto.status() != null ? TournamentStatus.fromVisCode(dto.status()) : t.getStatus());
    }

    private void validate(VisTournamentDto dto) {
        if (dto == null || dto.no() == null || dto.no() <= 0) {
            throw new VisApiException("FIVB tournament has no valid identifier");
        }
        validateDates(dto.startDate(), dto.endDate());
    }

    private void validateDates(java.time.LocalDate start, java.time.LocalDate end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new VisApiException("FIVB tournament has invalid dates");
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public TournamentResponse toResponse(Tournament tournament) {
        return new TournamentResponse(
                tournament.getId(),
                tournament.getName(),
                tournament.getSeason(),
                tournament.getGender(),
                tournament.getStartDate(),
                tournament.getEndDate(),
                tournament.getStatus()
        );
    }
}
