package com.example.cardmanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TransactionResponse(
        Long id,
        Long cardId,
        BigDecimal amount,
        String currency,
        String merchantName,
        LocalDateTime txnTime
) {
}
