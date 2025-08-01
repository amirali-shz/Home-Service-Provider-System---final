package org.example.homeServiceProviderSystemFinal.dto;

public record SubServiceResponseDTO(
        Long id,
        String name,
        String description,
        Double basePrice,
        Long parentServiceId,
        String parentServiceName
) {}

