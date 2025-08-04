package org.example.homeServiceProviderSystemFinal.domains.entity.users;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.AccountStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.ActivityStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;

import java.time.ZonedDateTime;
import java.util.Collection;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@DiscriminatorValue("expert")
@SuperBuilder
public class Expert extends Person {

    @Lob
    @Column(length = 300000)
    private byte[] image;

    @Enumerated(EnumType.STRING)
    private AccountStatus accountStatus;

    @Enumerated(EnumType.STRING)
    private ActivityStatus activityStatus;

    private Integer jobDoneCount = 0;

    private Integer sumPoints = 0;

    public Expert(String firstName, String lastName, String email, String password, Role personRole,
                  ZonedDateTime registrationDateAndTime, Wallet wallet, boolean enabled, byte[] image,
                  AccountStatus accountStatus, ActivityStatus activityStatus, Integer jobDoneCount, Integer sumPoints,
                  Collection<SubService> subServices) {
        super(firstName, lastName, email, password, personRole, registrationDateAndTime, wallet, enabled);
        this.image = image;
        this.accountStatus = accountStatus;
        this.activityStatus = activityStatus;
        this.jobDoneCount = jobDoneCount;
        this.sumPoints = sumPoints;
        this.subServices = subServices;
    }

    @ManyToMany(mappedBy = "experts", fetch = FetchType.LAZY)
    private Collection<SubService> subServices;

    @Transient
    public Double getRate() {
        if (jobDoneCount == null || jobDoneCount == 0) return 0.0;
        return sumPoints / (double) jobDoneCount;
    }

}
