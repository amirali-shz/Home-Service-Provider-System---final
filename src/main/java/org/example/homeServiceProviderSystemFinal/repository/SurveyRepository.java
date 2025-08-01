package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SurveyRepository extends JpaRepository<Survey, Long> {
}

