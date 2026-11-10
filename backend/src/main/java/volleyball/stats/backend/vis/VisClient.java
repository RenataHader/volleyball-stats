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
import java.util.Objects;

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
        return fetchList(
                requests.tournamentList(season),
                new ParameterizedTypeReference<VisResponses<List<VisTournamentDto>>>() {}
        );
    }

    public List<VisMatchDto> getMatches(int tournamentNo) {
        return fetchList(
                requests.matchList(tournamentNo),
                new ParameterizedTypeReference<VisResponses<List<VisMatchDto>>>() {}
        );
    }

    public VisLiveDto getLive(int matchNo) {
        String xml = requests.live(matchNo, properties.liveOptions());

        var response = post(xml, new ParameterizedTypeReference<VisLiveResponse>() {});

        var item = requireSingleResponse(response == null ? null : response.responses());

        requireNoError(item.error(), item.errors());

        if (item.volleyLive() == null) {
            throw new VisApiException("VIS response does not contain live data");
        }

        return item.volleyLive();
    }

    private <T> List<T> fetchList(
            String xml,
            ParameterizedTypeReference<VisResponses<List<T>>> responseType
    ) {
        var envelope = post(xml, responseType);

        var response = requireSingleResponse(envelope == null ? null : envelope.responses());

        requireNoError(response.error(), response.errors());

        List<T> items = response.data();

        if (items == null) {
            throw new VisApiException("VIS response has no data field");
        }

        if (items.stream().anyMatch(Objects::isNull)) {
            throw new VisApiException("VIS returned a list containing null items");
        }

        if (response.nbItems() != null && response.nbItems() != items.size()) {
            throw new VisApiException("VIS list size differs from nbItems");
        }

        if (response.totalNbItems() != null && response.totalNbItems() != items.size()) {
            throw new VisApiException("VIS returned an incomplete list");
        }

        return items;
    }

    private void requireNoError(VisResponse.VisError error, List<VisResponse.VisError> errors) {
        var first = error != null
                ? error
                : (errors == null || errors.isEmpty() ? null : errors.getFirst());

        if (first != null) {
            throw new VisApiException("VIS rejected the request: " + first.code() + " " + first.message());
        }
    }

    private <T> T requireSingleResponse(List<T> responses) {
        if (responses == null || responses.size() != 1) {
            throw new VisApiException("Expected exactly one VIS response");
        }

        T item = responses.getFirst();

        if (item == null) {
            throw new VisApiException("VIS returned an empty response item");
        }

        return item;
    }

    private <T> T post(String xml, ParameterizedTypeReference<T> responseType) {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("Request", xml);

        try {
            return http.post()
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(form)
                    .retrieve()
                    .body(responseType);
        } catch (RestClientResponseException exception) {
            throw new VisApiException(
                    "FIVB returned HTTP " + exception.getStatusCode().value(),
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
