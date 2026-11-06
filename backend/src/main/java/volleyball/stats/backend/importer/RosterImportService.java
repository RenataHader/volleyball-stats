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

@Service
@RequiredArgsConstructor
public class RosterImportService {

    private final PlayerRepository players;
    private final TournamentRosterRepository rosters;

    public Result savePlayers(
            Long tournamentTeamId,
            PlayerGender gender,
            VisLiveDto.TeamDto sourceTeam
    ) {
        int playersCreated = 0;
        int registrationsCreated = 0;

        for (var sourcePlayer : sourceTeam.players()) {
            var details = sourcePlayer.volleyballPlayer();

            var existingPlayer = players.findByFivbId(
                    details.noPlayer()
            );

            Player player;

            if (existingPlayer.isPresent()) {
                player = existingPlayer.get();

                if (player.getGender() != null
                        && player.getGender() != gender) {
                    throw new VisApiException(
                            "Existing player has a different gender"
                    );
                }

                player.updatePersonalDetails(
                        clean(details.firstNamePlayer()),
                        clean(details.lastNamePlayer()),
                        details.birthdate()
                );
            } else {
                player = players.save(new Player(
                        clean(details.firstNamePlayer()),
                        clean(details.lastNamePlayer()),
                        details.birthdate(),
                        gender,
                        null,
                        details.noPlayer()
                ));

                playersCreated++;
            }

            var existingRoster = rosters.findByFivbId(
                    details.no()
            );

            if (existingRoster.isPresent()) {
                var roster = existingRoster.get();

                if (!tournamentTeamId.equals(
                        roster.getTournamentTeamId())
                        || !player.getId().equals(
                        roster.getPlayerId())) {
                    throw new VisApiException(
                            "Registration belongs to another player or team"
                    );
                }

                roster.updateShirtNumber(sourcePlayer.noShirt());
                continue;
            }

            if (rosters.findByTournamentTeamIdAndPlayerId(
                    tournamentTeamId,
                    player.getId()
            ).isPresent()) {
                throw new VisApiException(
                        "Player already has a different registration "
                                + "for this tournament team"
                );
            }

            rosters.save(new TournamentRoster(
                    tournamentTeamId,
                    player.getId(),
                    sourcePlayer.noShirt(),
                    details.position() == null
                            ? null
                            : details.position().toString(),
                    heightInCentimetres(details.height()),
                    null,
                    details.no()
            ));

            registrationsCreated++;
        }

        return new Result(
                playersCreated,
                registrationsCreated,
                sourceTeam.players().size()
        );
    }

    private static String clean(String value) {
        return value == null || value.isBlank()
                ? null
                : value.strip();
    }

    private static Integer heightInCentimetres(Integer value) {
        if (value == null) {
            return null;
        }

        int centimetres = value / 10_000;

        if (centimetres <= 0) {
            throw new VisApiException("Invalid player height");
        }

        return centimetres;
    }

    public record Result(
            int playersCreated,
            int registrationsCreated,
            int playersProcessed
    ) {}
}