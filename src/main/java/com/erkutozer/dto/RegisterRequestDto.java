package com.erkutozer.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank @Size(min = 3, max = 50) String fullName,
        @NotBlank @Email @Size(min = 3, max = 50) String email,
        @NotBlank @Size(min = 8, max = 50, message = "Şifre en az 8 karakter olmalı") String password
) {
}
