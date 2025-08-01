package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotBlank;

public record AddressCreationDTO(@NotBlank(message = "this field cannot be blank!") String province,
                                 @NotBlank(message = "this field cannot be blank!") String city,
                                 @NotBlank(message = "this field cannot be blank!") String region,
                                 @NotBlank(message = "this field cannot be blank!") String detail) {
}
