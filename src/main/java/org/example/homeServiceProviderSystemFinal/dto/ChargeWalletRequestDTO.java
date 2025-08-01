package org.example.homeServiceProviderSystemFinal.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChargeWalletRequestDTO {

private Double amount;
private String creditCardNumber;
private Integer cvv2;
private Integer expMonth;
private Integer expYear;
private String secondPass;
private Integer captcha;

}
