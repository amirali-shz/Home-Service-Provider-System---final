package org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;

import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class SubService extends BaseEntity<Long> {

    private String name;

    private Double basePrice;

    private String description;

    @JsonIgnore
    @ManyToMany (fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinTable(
            name = "expert_sub_service",
            joinColumns = @JoinColumn(name = "sub_service_id"),
            inverseJoinColumns = @JoinColumn(name = "expert_id")
    )
    private Set<Expert> experts;

    @ManyToOne (fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    private ParentService parentService;

    public SubService(Long aLong, String name, Double basePrice, String description, Set<Expert> experts) {
        super(aLong);
        this.name = name;
        this.basePrice = basePrice;
        this.description = description;
        this.experts = experts;
    }
}
