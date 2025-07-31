package org.example.homeServiceProviderSystemFinal.dto;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;

import java.time.ZonedDateTime;

public record OrderFilterDTO(
        OrderStatus status,
        ZonedDateTime startDate,
        ZonedDateTime endDate,
        Long subServiceId
) {}
