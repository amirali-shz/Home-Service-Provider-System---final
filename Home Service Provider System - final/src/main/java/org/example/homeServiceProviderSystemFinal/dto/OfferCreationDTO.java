package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record OfferCreationDTO(@NotNull(message = "Price must be offered!") Double offeredPrice,
                               @NotNull(message = "Start time must be offered!")
                               @Future(message = "Start time must be in future!") LocalDateTime offeredStartTime,
                               @NotNull(message = "Start time must be offered!")
                               @Future(message = "Start time must be in future!") LocalDateTime offeredEndTime,
                               @NotNull(message = "Time period must be offered!") Integer offeredTimePeriod) {
}
