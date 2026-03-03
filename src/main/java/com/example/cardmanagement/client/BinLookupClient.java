package com.example.cardmanagement.client;

import com.example.cardmanagement.dto.ExternalBinInfo;
import com.example.cardmanagement.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.reactive.function.client.WebClientResponseException;

@Component
@RequiredArgsConstructor
public class BinLookupClient {
    private final WebClient binLookupWebClient;
    @Value("${external.bin-lookup.api-key:}")
    private String apiKey;
    @Value("${external.bin-lookup.endpoint:/v1/bin}")
    private String endpoint;

    public ExternalBinInfo lookupBin(String bin) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new ExternalServiceException("API Ninjas key is missing. Set API_NINJAS_API_KEY.");
        }
        try {
            BinLookupRawResponse[] rawList = binLookupWebClient.get()
                    .uri(uriBuilder -> uriBuilder.path(endpoint).queryParam("bin", bin).build())
                    .header("X-Api-Key", apiKey)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .bodyToMono(BinLookupRawResponse[].class)
                    .block();

            if (rawList == null || rawList.length == 0 || rawList[0] == null) {
                throw new ExternalServiceException("BIN lookup returned an empty response");
            }
            BinLookupRawResponse raw = rawList[0];

            return new ExternalBinInfo(
                    raw.bin() == null ? bin : raw.bin(),
                    raw.brand(),
                    raw.type(),
                    raw.category(),
                    raw.issuer(),
                    raw.isoCode2(),
                    raw.isoCode3(),
                    raw.country()
            );
        } catch (WebClientResponseException ex) {
            throw new ExternalServiceException("BIN lookup failed with status " + ex.getStatusCode().value(), ex);
        } catch (WebClientRequestException ex) {
            throw new ExternalServiceException("BIN lookup endpoint is unreachable", ex);
        }
    }
}
