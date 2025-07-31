package org.example.homeServiceProviderSystemFinal.domains.entity.payment;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;

import java.time.LocalDateTime;

@Entity
@Table(name = "transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Transaction extends BaseEntity<Long> {

    private String CreditCardNumber;
    private LocalDateTime transactionTime = LocalDateTime.now();
    private Double amount;
    private TransactionType type;


    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private Wallet wallet;
}
