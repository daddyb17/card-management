package com.example.cardmanagement.dto;

import com.example.cardmanagement.entity.CardStatus;
import com.example.cardmanagement.entity.CardType;

public record UpdateCardRequest(
        CardType cardType,
        CardStatus status
) {
}
