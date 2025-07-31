package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.dto.SurveyCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SurveyResponseDTO;

import java.util.List;

public interface SurveyService {

    Survey save(Survey survey);

    Survey findSurveyById(Long id);

    SurveyResponseDTO getDTOById(Long id);

    List<Survey> findAll ();

    SurveyResponseDTO createCustomerSurvey(SurveyCreationDTO surveyCreationDTO, Long orderId);
}
