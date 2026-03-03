package com.example.cardmanagement.dto;

import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardType;
import java.time.LocalDateTime;

public record CardResponse(
        Long id,
        Long cardholderId,
        String maskedPan,
        CardStatus status,
        CardType cardType,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
