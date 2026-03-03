package com.example.cardmanagement.dto;

public record CardBinInfoResponse(
        CardResponse card,
        ExternalBinInfo binInfo
) {
}
