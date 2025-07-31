package org.example.homeServiceProviderSystemFinal.repository;


import org.example.homeServiceProviderSystemFinal.domains.entity.users.Manager;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ManagerRepository extends org.springframework.data.jpa.repository.JpaRepository<Manager, Long> {

    Optional<Manager> findByEmail(String email);


}
