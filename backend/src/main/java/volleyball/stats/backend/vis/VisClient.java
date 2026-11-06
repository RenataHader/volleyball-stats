package volleyball.stats.backend.vis;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import volleyball.stats.backend.vis.dto.*;
import java.util.List;

@Component
public class VisClient {
    private final RestClient http;
    private final VisRequestFactory requests;
    private final VisProperties properties;

    public VisClient(RestClient visRestClient, VisRequestFactory requests, VisProperties properties) {
        this.http = visRestClient;
        this.requests = requests;
        this.properties = properties;
    }

    public List<VisTournamentDto> getTournaments(String season) {
        return execute(requests.tournamentList(season),
                new ParameterizedTypeReference<VisResponses<List<VisTournamentDto>>>() {});
    }

    public List<VisMatchDto> getMatches(int tournamentNo) {
        return execute(requests.matchList(tournamentNo),
                new ParameterizedTypeReference<VisResponses<List<VisMatchDto>>>() {});
    }

    public VisLiveDto getLive(int matchNo) {
        var form = new LinkedMultiValueMap<String, String>();

        form.add(
                "Request",
                requests.live(matchNo, properties.liveOptions())
        );

        try {
            var response = http.post()
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(VisLiveResponse.class);

            if (response == null
                    || response.responses() == null
                    || response.responses().size() != 1) {
                throw new VisApiException(
                        "Expected exactly one VIS live response"
                );
            }

            var item = response.responses().getFirst();

            if (item == null
                    || item.volleyLive() == null
                    || item.volleyLive().match() == null) {
                throw new VisApiException(
                        "VIS response does not contain match details"
                );
            }

            var live = item.volleyLive();

            if (!Integer.valueOf(matchNo).equals(live.match().no())) {
                throw new VisApiException(
                        "VIS returned a different match than requested"
                );
            }

            return live;

        } catch (RestClientResponseException exception) {
            throw new VisApiException(
                    "FIVB returned HTTP "
                            + exception.getStatusCode().value(),
                    exception
            );

        } catch (RestClientException exception) {
            throw new VisApiException(
                    "Cannot read FIVB live JSON response or connect to FIVB",
                    exception
            );
        }
    }

    private <T> T execute(
            String xml,
            ParameterizedTypeReference<VisResponses<T>> type
    ) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("Request", xml);

        try {
            var envelope = http.post()
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(type);

            if (envelope == null
                    || envelope.responses() == null
                    || envelope.responses().size() != 1) {
                throw new VisApiException(
                        "Expected exactly one VIS response"
                );
            }

            var response = envelope.responses().getFirst();

            if (response == null) {
                throw new VisApiException(
                        "VIS returned an empty response item"
                );
            }

            if (response.error() != null
                    || response.errors() != null
                    && !response.errors().isEmpty()) {
                throw new VisApiException(
                        "VIS rejected the request"
                );
            }

            if (response.data() == null) {
                throw new VisApiException(
                        "VIS response has no data field"
                );
            }

            if (response.data() instanceof List<?> items) {
                if (items.stream().anyMatch(java.util.Objects::isNull)) {
                    throw new VisApiException(
                            "VIS returned a list containing null items"
                    );
                }

                if (response.nbItems() != null
                        && response.nbItems() != items.size()) {
                    throw new VisApiException(
                            "VIS list size differs from nbItems"
                    );
                }

                if (response.totalNbItems() != null
                        && response.totalNbItems() != items.size()) {
                    throw new VisApiException(
                            "VIS returned an incomplete list"
                    );
                }
            }

            return response.data();

        } catch (RestClientResponseException exception) {
            throw new VisApiException(
                    "FIVB returned HTTP "
                            + exception.getStatusCode().value(),
                    exception
            );

        } catch (RestClientException exception) {
            throw new VisApiException(
                    "Cannot read FIVB JSON response or connect to FIVB",
                    exception
            );
        }
    }
}
