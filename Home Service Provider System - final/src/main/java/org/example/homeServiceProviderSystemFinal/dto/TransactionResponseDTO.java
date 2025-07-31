package org.example.homeServiceProviderSystemFinal.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionResponseDTO {
    private Double amount;
    private TransactionType type;
    private LocalDateTime transactionDate;
}
