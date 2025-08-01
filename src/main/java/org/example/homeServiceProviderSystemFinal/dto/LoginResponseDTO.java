package org.example.homeServiceProviderSystemFinal.dto;

public record LoginResponseDTO(
        Long id,
        String firstName,
        String lastName,
        String email
) {}