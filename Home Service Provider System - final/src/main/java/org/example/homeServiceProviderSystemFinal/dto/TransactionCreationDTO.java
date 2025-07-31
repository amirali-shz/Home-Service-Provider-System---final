package org.example.homeServiceProviderSystemFinal.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransactionCreationDTO {

    @NotNull(message = "transaction type must be filled!")
    private TransactionType type;

    @NotNull(message = "transaction amount must be filled!")
    private Double amount;

    private String CardNumber;

    public TransactionCreationDTO(Double amount) {
        this.amount = amount;
    }
}
