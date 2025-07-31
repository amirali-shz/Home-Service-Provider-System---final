package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubServiceCreationDTO(@NotBlank(message = "you should choose a name for sub-service!") String name,
                                    String description,
                                    @NotNull(message = "base price must be filled!") Double basePrice) {
}
