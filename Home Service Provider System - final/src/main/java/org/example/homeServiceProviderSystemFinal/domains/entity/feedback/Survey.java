package org.example.homeServiceProviderSystemFinal.domains.entity.feedback;


import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.example.homeServiceProviderSystemFinal.domains.entity.baseEntity.BaseEntity;

@Entity
@Table(name = "survay")
@Getter
@Setter
@ToString
@NoArgsConstructor
public class Survey extends BaseEntity<Long> {

    private Integer grade;

    private String opinion;

    public Survey(Integer grade, String opinion) {
        this.grade = grade;
        this.opinion = opinion;
    }
}
