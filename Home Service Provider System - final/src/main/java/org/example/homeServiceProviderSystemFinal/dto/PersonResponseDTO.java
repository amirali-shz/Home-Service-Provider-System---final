package org.example.homeServiceProviderSystemFinal.dto;

import lombok.Builder;

import java.util.List;

@Builder
public record PersonResponseDTO(
        Long id,
        String fullName,
        String email,
        String role,
        Integer rate,
        List<String> services
) {}