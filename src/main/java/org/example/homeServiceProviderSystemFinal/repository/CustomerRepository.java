package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmail(String email);

    @Query("select c from Customer c where c.id = :id")
    Optional<Customer> findById(Long id);
}
