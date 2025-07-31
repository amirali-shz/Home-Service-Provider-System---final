package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginDTO(@NotBlank(message = "email must be filled!") String email,
                       @NotBlank(message = "password must be filled!") String password) {
}
