package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotBlank;

public record MainServiceCreationDTO(@NotBlank(message = "Name of main service must be filled!") String name) {
}
