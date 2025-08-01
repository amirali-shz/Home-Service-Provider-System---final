package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;

public record OrderCreationDTO(String description,
                               @NotNull(message = "Offered price must be filled!") Double offeredPrice,
                               @NotNull(message = "Start date and time must be filled!") ZonedDateTime startDateAndTime,
                               @NotNull(message = "Address must be filled!") AddressCreationDTO address) {
}
