package org.example.homeServiceProviderSystemFinal.dto;

public record SearchFiltersDTO(String role,
                               String name,
                               String serviceName,
                               Double minRate,
                               Double maxRate) {
}