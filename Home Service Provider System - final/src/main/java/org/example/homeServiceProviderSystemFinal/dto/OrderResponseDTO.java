package org.example.homeServiceProviderSystemFinal.dto;

import java.time.ZonedDateTime;

public record OrderResponseDTO(
        Long id,
        String description,
        Double offeredPrice,
        ZonedDateTime startDateAndTime,
        String customerFirstName,
        String customerLastName,
        Long subServiceId,
        String subServiceName
) {}
