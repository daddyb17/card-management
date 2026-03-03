package com.example.cardmanagement.dto;

import java.time.LocalDateTime;

public record CardholderResponse(
        Long id,
        String name,
        String icNo,
        String email,
        String phone,
        LocalDateTime createdAt
) {
}
