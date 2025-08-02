package org.example.homeServiceProviderSystemFinal.dto;

import java.time.ZonedDateTime;

public record OrderSecondResponseDTO(
        Long id,
        String description,
        Double offeredPrice,
        ZonedDateTime startDateAndTime,
        String customerFirstName,
        String customerLastName,
        String subServiceId,
        String subServiceName,
        Long selectedOfferId,
        Integer surveyGrade
) {
}
