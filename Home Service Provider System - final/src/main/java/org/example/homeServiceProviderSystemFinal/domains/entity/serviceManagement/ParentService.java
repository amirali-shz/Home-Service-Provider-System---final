package org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;

@Entity
@Table (name = "parent_service")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ParentService extends BaseEntity<Long> {

    @Column(unique = true, nullable = false)
    private String name;

}
