package org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement;


import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.address.Address;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;

import java.time.ZonedDateTime;
import java.util.Set;

@Entity
@Table(name = "orders")
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class Order extends BaseEntity<Long> {

    private String description;

    private Double offeredPrice;

    private ZonedDateTime orderStartDateAndTime;

    private ZonedDateTime creationDateAndTime = ZonedDateTime.now();

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    private Customer customer;

    @ManyToOne
    private SubService subService;

    @OneToOne (cascade = CascadeType.PERSIST)
    private Address address;

    public Order(Long aLong, String description, Double offeredPrice, ZonedDateTime orderStartDateAndTime,
                 ZonedDateTime creationDateAndTime, OrderStatus status, Customer customer, Expert expert,
                 Address address) {
        super(aLong);
        this.description = description;
        this.offeredPrice = offeredPrice;
        this.orderStartDateAndTime = orderStartDateAndTime;
        this.creationDateAndTime = creationDateAndTime;
        this.status = status;
        this.customer = customer;
        this.address = address;
    }

    @OneToMany(mappedBy = "order")
    private Set<Offer> offers;

    @OneToOne
    private Offer selectedOffer;

    @OneToOne
    private Survey survey;
}
