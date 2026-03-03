package com.example.cardmanagement.dto;

public record ExternalBinInfo(
        String bin,
        String brand,
        String type,
        String category,
        String issuer,
        String isoCode2,
        String isoCode3,
        String country
) {
}
