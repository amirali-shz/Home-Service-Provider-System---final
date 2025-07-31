package org.example.homeServiceProviderSystemFinal.domains.entity.email;

import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;

import java.time.LocalDateTime;

@Entity
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@SuperBuilder
public class EmailVerificationToken extends BaseEntity<Long> {

    private String token;

    private LocalDateTime expiryDate;

    @OneToOne
    private Person user;

}
