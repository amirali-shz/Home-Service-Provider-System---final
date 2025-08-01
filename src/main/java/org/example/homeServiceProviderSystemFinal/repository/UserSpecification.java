package org.example.homeServiceProviderSystemFinal.repository;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.springframework.data.jpa.domain.Specification;

public class UserSpecification {

    public static Specification<Person> hasRole(String role) {
        return (root, query, cb) -> cb.equal(root.get("role"), role);
    }

    public static Specification<Person> nameContains(String name) {
        return (root, query, cb) ->
                cb.like(cb.lower(root.get("fullName")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Person> hasService(String serviceName) {
        return (root, query, cb) -> {
            Join<Person, SubService> serviceJoin = root.join("services", JoinType.LEFT);
            return cb.equal(serviceJoin.get("name"), serviceName);
        };
    }

    public static Specification<Person> minRate(Double minRate) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("rate"), minRate);
    }

    public static Specification<Person> maxRate(Double maxRate) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("rate"), maxRate);
    }
}
