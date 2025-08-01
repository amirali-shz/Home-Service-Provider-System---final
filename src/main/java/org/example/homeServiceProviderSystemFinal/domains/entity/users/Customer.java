package org.example.homeServiceProviderSystemFinal.domains.entity.users;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;

import java.time.ZonedDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@DiscriminatorValue("customer")
@SuperBuilder
public class Customer extends Person {

    public Customer(String firstName, String lastName, String email, String password, Role personRole, ZonedDateTime registrationDateAndTime, Wallet wallet, boolean enabled) {
        super(firstName, lastName, email, password, personRole, registrationDateAndTime, wallet, enabled);
    }

    public String toString() {
        return "Customer()";
    }
}
