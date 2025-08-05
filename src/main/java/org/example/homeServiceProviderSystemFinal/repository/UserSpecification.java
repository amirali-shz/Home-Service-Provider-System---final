package org.example.homeServiceProviderSystemFinal.repository;

import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<Person> hasRole(String role) {
        return (root, query, cb) -> cb.equal(root.get("personRole"), Role.valueOf(role));
    }

    public static Specification<Person> nameContains(String name) {
        return (root, query, cb) -> cb.like(
                cb.lower(cb.concat(cb.concat(root.get("firstName"), " "), root.get("lastName"))),
                "%" + name.toLowerCase() + "%"
        );
    }

    public static Specification<Person> hasService(String serviceName) {
        return (root, query, cb) -> {
            if (!query.getResultType().equals(Long.class)) {
                root.fetch("subServices", JoinType.INNER);
                query.distinct(true);
            }
            Join<Person, SubService> join = root.join("subServices", JoinType.INNER);
            return cb.like(join.get("name"), "%" + serviceName + "%");
        };
    }


    public static Specification<Person> minRate(Double minRate) {
        return (root, query, cb) -> {
            if (!Expert.class.isAssignableFrom(root.getJavaType())) return cb.conjunction();

            Expression<Number> sumPoints = root.get("sumPoints");
            Expression<Number> jobDoneCount = cb.nullif(root.get("jobDoneCount"), 0);

            Expression<Number> rateExpr = cb.quot(sumPoints, jobDoneCount);

            return cb.ge(rateExpr, minRate);
        };
    }

    public static Specification<Person> maxRate(Double maxRate) {
        return (root, query, cb) -> {
            if (!Expert.class.isAssignableFrom(root.getJavaType())) return cb.conjunction();

            Expression<Number> sumPoints = root.get("sumPoints");
            Expression<Number> jobDoneCount = cb.nullif(root.get("jobDoneCount"), 0);

            Expression<Number> rateExpr = cb.quot(sumPoints, jobDoneCount);

            return cb.le(rateExpr, maxRate);
        };
    }


}
