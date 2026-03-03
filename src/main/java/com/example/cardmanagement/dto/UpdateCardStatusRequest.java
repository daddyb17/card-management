package com.example.cardmanagement.dto;

import com.example.cardmanagement.entity.CardStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateCardStatusRequest(@NotNull CardStatus status) {
}
