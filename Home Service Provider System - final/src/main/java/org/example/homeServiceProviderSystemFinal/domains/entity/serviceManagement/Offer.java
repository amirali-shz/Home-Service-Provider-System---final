package org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OfferStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;

import java.time.Duration;
import java.time.LocalDateTime;


@Entity
@Table(name = "offer")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Offer extends BaseEntity<Long> {

    private LocalDateTime createdAt = LocalDateTime.now();

    private Double offeredPrice;

    private LocalDateTime offeredStartTime;

    private LocalDateTime offeredEndTime;

    private Duration offeredTimePeriod;

    @Enumerated(EnumType.STRING)
    private OfferStatus offeredStatus;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private Expert expert;

    public Offer(Long aLong, LocalDateTime createdAt, Double offeredPrice, LocalDateTime offeredStartTime,
                 LocalDateTime offeredEndTime, OfferStatus offeredStatus, Order order, Expert expert) {
        super(aLong);
        this.createdAt = createdAt;
        this.offeredPrice = offeredPrice;
        this.offeredStartTime = offeredStartTime;
        this.offeredEndTime = offeredEndTime;
        this.offeredStatus = offeredStatus;
        this.order = order;
        this.expert = expert;
    }

}
