package org.example.homeServiceProviderSystemFinal.dto;

import java.time.LocalDateTime;

public record OfferResponseDTO(
        Long id,
        Double offeredPrice,
        LocalDateTime offeredStartTime,
        LocalDateTime offeredEndTime,
        String expertFullName
) {}
