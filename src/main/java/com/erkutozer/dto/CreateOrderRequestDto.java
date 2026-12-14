package com.erkutozer.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;

public record CreateOrderRequestDto(
        @NotBlank @Size(min = 2, max = 20) String fullName,
        @NotBlank @Email @Size(min = 3, max = 40) String email,
        @NotBlank @Pattern(regexp = "^05\\d{9}$", message = "05 ile başlayan 11 haneli numara girin") String phone,
        @NotBlank @Size(min = 3, max = 20) String city,
        @NotBlank @Size(min = 10, max = 50) String address,
        @NotEmpty List<@Valid OrderItemRequestDto> items
) {
}
