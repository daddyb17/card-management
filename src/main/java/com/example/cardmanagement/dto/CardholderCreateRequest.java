package com.example.cardmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.example.cardmanagement.validation.TrimmedEmail;

public record CardholderCreateRequest(
        @NotBlank @Size(max = 120) String name,
        @NotBlank @Size(max = 50) String icNo,
        @NotBlank @TrimmedEmail @Size(max = 150) String email,
        @NotBlank @Size(max = 30) String phone
) {
}
