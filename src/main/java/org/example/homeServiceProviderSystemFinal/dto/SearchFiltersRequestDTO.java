package org.example.homeServiceProviderSystemFinal.dto;

public record SearchFiltersRequestDTO(String role,
                                      String name,
                                      String serviceName,
                                      Double minRate,
                                      Double maxRate) {
}