package com.example.cardmanagement.client;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BinLookupRawResponse(
        String bin,
        String brand,
        String type,
        String category,
        @JsonAlias({"issuer", "bank"}) String issuer,
        @JsonProperty("iso_code2") String isoCode2,
        @JsonProperty("iso_code3") String isoCode3,
        String country
) {
}
