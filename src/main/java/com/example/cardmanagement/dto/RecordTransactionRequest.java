package com.example.cardmanagement.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RecordTransactionRequest(
        @NotNull Long cardId,
        @NotNull @DecimalMin(value = "0.01", message = "Amount must be greater than zero") BigDecimal amount,
        @NotBlank @Size(max = 10) String currency,
        @NotBlank @Size(max = 160) String merchantName,
        LocalDateTime txnTime
) {
}
