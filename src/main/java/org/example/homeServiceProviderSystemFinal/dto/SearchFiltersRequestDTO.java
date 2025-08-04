package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record SearchFiltersRequestDTO(String role,
                                      String name,
                                      String serviceName,
                                      @Min(value = 0, message = "the min rate cannot be under 0!")
                                      Double minRate,
                                      @Max(value = 5, message = "the max rate cannot be over 5!")
                                      Double maxRate) {
}