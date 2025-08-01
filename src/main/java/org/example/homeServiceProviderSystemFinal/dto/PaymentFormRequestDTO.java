package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentFormRequestDTO {

    @NotNull(message = "must be filled!")
    private Double amount;

    @NotBlank(message = "must be filled!")
    private String cardNumber;

    @NotNull(message = "must be filled!")
    private Integer cvv2;

    @NotNull(message = "must be filled!")
    private Integer month;

    @NotNull(message = "must be filled!")
    private Integer year;

    @NotNull(message = "must be filled!")
    private Integer secondPass;

    @NotNull(message = "must be filled!")
    private Integer captcha;


}
