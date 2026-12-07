package volleyball.stats.backend.importer;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import volleyball.stats.backend.player.Player;
import volleyball.stats.backend.player.PlayerGender;
import volleyball.stats.backend.player.PlayerRepository;
import volleyball.stats.backend.tournamentroster.TournamentRoster;
import volleyball.stats.backend.tournamentroster.TournamentRosterRepository;
import volleyball.stats.backend.vis.VisApiException;
import volleyball.stats.backend.vis.dto.VisLiveDto;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RosterImportService {

    /** API FIVB zwraca wzrost pomnożony przez 10 000 względem centymetrów. */
    private static final int VIS_HEIGHT_UNITS_PER_CM = 10_000;

    private final PlayerRepository players;
    private final TournamentRosterRepository rosters;

    public Result savePlayers(Long tournamentTeamId, PlayerGender gender, VisLiveDto.TeamDto sourceTeam) {
        var sourcePlayers = sourceTeam.players();

        var playersByNo = players
                .findAllByFivbIdIn(sourcePlayers.stream().map(p -> p.volleyballPlayer().noPlayer()).toList())
                .stream()
                .collect(Collectors.toMap(Player::getFivbId, Function.identity()));

        var rostersByRegistration = rosters
                .findAllByFivbIdIn(sourcePlayers.stream().map(p -> p.volleyballPlayer().no()).toList())
                .stream()
                .collect(Collectors.toMap(TournamentRoster::getFivbId, Function.identity()));

        var rosterPlayerIds = rosters.findAllByTournamentTeamId(tournamentTeamId)
                .stream()
                .map(TournamentRoster::getPlayerId)
                .collect(Collectors.toSet());

        var rosterByPlayerNo = new HashMap<Integer, TournamentRoster>();
        int playersCreated = 0;
        int registrationsCreated = 0;

        for (var sourcePlayer : sourcePlayers) {
            var details = sourcePlayer.volleyballPlayer();

            Player player = playersByNo.get(details.noPlayer());

            if (player == null) {
                player = players.save(new Player(
                        clean(details.firstNamePlayer()),
                        clean(details.lastNamePlayer()),
                        details.birthdate(),
                        gender,
                        details.noPlayer()));
                playersCreated++;
            } else {
                if (player.getGender() != null && player.getGender() != gender) {
                    throw new VisApiException("Existing player has a different gender");
                }
                player.updatePersonalDetails(
                        clean(details.firstNamePlayer()),
                        clean(details.lastNamePlayer()),
                        details.birthdate());
            }

            var roster = rostersByRegistration.get(details.no());

            if (roster != null) {
                if (!tournamentTeamId.equals(roster.getTournamentTeamId())
                        || !player.getId().equals(roster.getPlayerId())) {
                    throw new VisApiException("Registration belongs to another player or team");
                }
                roster.updateShirtNumber(sourcePlayer.noShirt());
            } else {
                if (rosterPlayerIds.contains(player.getId())) {
                    throw new VisApiException("Player already has a different registration for this tournament team");
                }
                roster = rosters.save(new TournamentRoster(
                        tournamentTeamId,
                        player.getId(),
                        sourcePlayer.noShirt(),
                        details.position() == null ? null : details.position().toString(),
                        heightInCentimetres(details.height()),
                        details.no()));
                registrationsCreated++;
            }

            rosterByPlayerNo.put(details.noPlayer(), roster);
        }

        return new Result(rosterByPlayerNo, playersCreated, registrationsCreated);
    }

    private static String clean(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }

    private static Integer heightInCentimetres(Integer value) {
        if (value == null) {
            return null;
        }

        int centimetres = value / VIS_HEIGHT_UNITS_PER_CM;

        if (centimetres <= 0) {
            throw new VisApiException("Invalid player height");
        }

        return centimetres;
    }

    public record Result(
            Map<Integer, TournamentRoster> rosterByPlayerNo,
            int playersCreated,
            int registrationsCreated
    ) {}
}