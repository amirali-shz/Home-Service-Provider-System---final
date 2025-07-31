package org.example.homeServiceProviderSystemFinal.dto;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;

import java.time.ZonedDateTime;

public record OrderSummaryDTO(
        Long id,
        String description,
        Double offeredPrice,
        ZonedDateTime creationDate,
        OrderStatus status,
        String subServiceName
) {}
