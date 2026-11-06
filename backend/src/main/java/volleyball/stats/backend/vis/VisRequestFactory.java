package volleyball.stats.backend.vis;

import org.springframework.stereotype.Component;

import javax.xml.stream.XMLOutputFactory;
import javax.xml.stream.XMLStreamWriter;
import javax.xml.stream.XMLStreamException;
import java.io.StringWriter;
import java.util.Map;

@Component
public class VisRequestFactory {

    private enum RequestType {
        TOURNAMENT_LIST("GetVolleyTournamentList"),
        MATCH_LIST("GetVolleyMatchList"),
        LIVE("GetVolleyLive");

        private final String visName;

        RequestType(String visName) {
            this.visName = visName;
        }
    }

    private static final String TOURNAMENT_FIELDS = String.join(" ",
            "No", "Code", "Name", "Season", "Gender", "StartDate", "EndDate",
            "Status", "Type", "TeamType", "ContainsStatistics", "IsVisManaged");

    private static final String MATCH_FIELDS =
            "No NoTournament Status";

    public String tournamentList(String season) {
        if (season == null || season.isBlank()) {
            throw new IllegalArgumentException("Season must not be blank");
        }

        return buildRequest(RequestType.TOURNAMENT_LIST,
                Map.of("Fields", TOURNAMENT_FIELDS),
                Map.of("Seasons", season.strip())
        );

    }

    public String matchList(int tournamentId){
        requirePositive(tournamentId, "Tournament ID");

        return buildRequest(RequestType.MATCH_LIST,
                Map.of("Fields", MATCH_FIELDS),
                Map.of("NoTournament", Integer.toString(tournamentId))
        );
    }

    public String live(int matchId, int options) {
        requirePositive(matchId, "Match ID");
        requirePositive(options, "Live options");

        return buildRequest(RequestType.LIVE,
                Map.of("No", Integer.toString(matchId), "Options", Integer.toString(options)),
                Map.of()
        );
    }

    private String buildRequest(RequestType type, Map<String, String> attributes, Map<String, String> filters){

        StringWriter output = new StringWriter();

        try {
            XMLStreamWriter xml = XMLOutputFactory.newFactory().createXMLStreamWriter(output);

            try {
                xml.writeStartElement("Requests");
                xml.writeStartElement("Request");
                xml.writeAttribute("Type", type.visName);

                for (var attribute : attributes.entrySet()) {
                    xml.writeAttribute(
                            attribute.getKey(),
                            attribute.getValue()
                    );
                }

                if (!filters.isEmpty()) {
                    xml.writeEmptyElement("Filter");

                    for (var filter : filters.entrySet()) {
                        xml.writeAttribute(
                                filter.getKey(),
                                filter.getValue()
                        );
                    }
                }
                xml.writeEndElement();
                xml.writeEndElement();
                xml.flush();

                return output.toString();
            } finally {
                xml.close();
            }
        } catch (XMLStreamException exception) {
            throw new IllegalStateException("cannot build VIS request " + type.visName, exception);
        }
    }

    private void requirePositive(int value, String fieldName) {
        if (value <= 0) {
            throw new IllegalArgumentException(fieldName + " must be positive");
        }
    }

}
