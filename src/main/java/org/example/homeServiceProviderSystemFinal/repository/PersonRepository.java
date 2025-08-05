package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PersonRepository extends JpaRepository<Person, Long> , JpaSpecificationExecutor<Person> {

    @Query("select p from #{#entityName} p where p.email = :email")
    Optional<Person> findByEmail(@Param("email") String email);


}
