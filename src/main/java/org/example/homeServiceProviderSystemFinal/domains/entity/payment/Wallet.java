package org.example.homeServiceProviderSystemFinal.domains.entity.payment;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;

import java.util.Set;

@Entity
@Table(name = "wallet")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Wallet extends BaseEntity<Long> {

    private Double balance;

    @OneToOne
    @JoinColumn(name = "person_id")
    private Person person;

    @OneToMany(mappedBy = "wallet")
    private Set<Transaction> transactions;

}
