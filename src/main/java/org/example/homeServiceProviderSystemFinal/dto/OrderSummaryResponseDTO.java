package org.example.homeServiceProviderSystemFinal.dto;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;

import java.time.ZonedDateTime;

public record OrderSummaryResponseDTO(
        Long id,
        String description,
        Double offeredPrice,
        ZonedDateTime creationDate,
        OrderStatus status,
        String subServiceName
) {}
