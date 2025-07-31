package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ExpertUpdateProfileDTO(String email,
                                     @Size(min = 8, message = "password must be at least 8 characters!")
                                     @Pattern(
                                             regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,}$",
                                             message = "password must contain words and numbers and it must be at least 8 characters!"
                                     )String password,
                                     @Size(min = 300000, message = "image must be at last 300 kb!") byte[] image) {
}
