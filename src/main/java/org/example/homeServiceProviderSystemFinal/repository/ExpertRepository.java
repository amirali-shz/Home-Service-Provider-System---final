package org.example.homeServiceProviderSystemFinal.repository;


import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ExpertRepository extends JpaRepository<Expert, Long> {

    @Query("SELECT e.sumPoints * 1.0 / e.jobDoneCount FROM Expert e WHERE e.id = :expertId AND e.jobDoneCount > 0")
    Double findExpertScoreById(@Param("expertId") Long expertId);

    @Query("select p from #{#entityName} p where p.email = :email")
    Optional<Expert> findByEmail(@Param("email") String email);

    @Query("select e from Expert e where e.id = :id")
    Optional<Expert> findById (@Param("id") Long id);
}
