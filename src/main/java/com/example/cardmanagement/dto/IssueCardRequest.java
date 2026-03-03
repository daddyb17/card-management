package com.example.cardmanagement.dto;

import com.example.cardmanagement.entity.CardType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record IssueCardRequest(
        @NotNull Long cardholderId,
        @NotBlank @Pattern(regexp = "\\d{12,19}", message = "PAN must contain 12-19 digits") String pan,
        @NotNull CardType cardType
) {
}
