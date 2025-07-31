package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CustomerUpdateProfileDTO(String firstName,
                                       String lastName,
                                       String email,
                                       @Size(min = 8, message = "password must be at least 8 characters!")
                                       @Pattern(
                                               regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$",
                                               message = "password must contain words and numbers and it must be at least 8 characters!"
                                       ) String password) {
}
