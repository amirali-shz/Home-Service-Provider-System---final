package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SurveyService;
import org.example.homeServiceProviderSystemFinal.dto.SurveyCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SurveyResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.SurveyRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SurveyServiceImp implements SurveyService {

    private final SurveyRepository repository;
    private final Mapper mapper;
    private final OrderService orderService;
    private final ExpertService expertService;
    private final ValidatorUtil validatorUtil;

    //CRUD Methods

    @Override
    public Survey save(Survey survey) {
        return repository.save(survey);
    }

    @Override
    public Survey findSurveyById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Survey not found"));
    }

    @Override
    public SurveyResponseDTO getDTOById(Long id) {
        return mapper.SurveyEntityToResponseDto(findSurveyById(id));
    }

    @Override
    public List<Survey> findAll() {
        return repository.findAll();
    }

    //SPECIFIC METHODS

    @Override
    public SurveyResponseDTO createCustomerSurvey(SurveyCreationDTO surveyCreationDTO, Long orderId) {
        validatorUtil.validate(surveyCreationDTO);
        Survey survey = new Survey(surveyCreationDTO.grade(), surveyCreationDTO.opinion());
        Survey savedSurvey = save(survey);

        Order foundOrder = orderService.findOrderById(orderId);
        foundOrder.setSurvey(survey);
        orderService.save(foundOrder);

        Expert expert = foundOrder.getSelectedOffer().getExpert();
        expert.setSumPoints(expert.getSumPoints() + surveyCreationDTO.grade());
        expert.setJobDoneCount(expert.getJobDoneCount() + 1);
        expertService.save(expert);

        return mapper.SurveyEntityToResponseDto(savedSurvey);
    }
}
