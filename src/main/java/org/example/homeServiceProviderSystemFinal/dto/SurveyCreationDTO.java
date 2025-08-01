package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SurveyCreationDTO(@NotNull(message = "you should give the expert a grade!")
                                @Min(value = 1, message = "the grade must be between 1 to 5!")
                                @Max(value = 5, message = "the grade must be between 1 to 5!") Integer grade,
                                String opinion) {
}
