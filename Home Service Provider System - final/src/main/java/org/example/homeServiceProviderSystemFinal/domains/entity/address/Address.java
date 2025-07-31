package org.example.homeServiceProviderSystemFinal.domains.entity.address;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;

@Entity
@Table(name = "Address")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class Address extends BaseEntity<Long> {

    private String province;
    private String city;
    private String region;
    private String detail;

}
