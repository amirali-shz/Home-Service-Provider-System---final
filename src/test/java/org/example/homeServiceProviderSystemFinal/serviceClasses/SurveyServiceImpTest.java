package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.SurveyServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.dto.SurveyCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SurveyResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.SurveyRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SurveyServiceImpTest {

    SurveyRepository repository;
    Mapper mapper;
    OrderService orderService;
    ExpertService expertService;
    ValidatorUtil validatorUtil;

    SurveyServiceImp service;

    @BeforeEach
    void setup() {
        repository = mock(SurveyRepository.class);
        mapper = mock(Mapper.class);
        orderService = mock(OrderService.class);
        expertService = mock(ExpertService.class);
        validatorUtil = mock(ValidatorUtil.class);

        service = new SurveyServiceImp(repository, mapper, orderService, expertService, validatorUtil);
    }

    @Test
    void findSurveyById_shouldReturnSurvey_whenFound() {
        Survey survey = new Survey();
        when(repository.findById(1L)).thenReturn(Optional.of(survey));

        Survey result = service.findSurveyById(1L);

        assertThat(result).isSameAs(survey);
    }

    @Test
    void findSurveyById_shouldThrowNotFoundException_whenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findSurveyById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("Survey not found");
    }

    @Test
    void save_shouldCallRepositorySave() {
        Survey survey = new Survey();
        when(repository.save(survey)).thenReturn(survey);

        Survey result = service.save(survey);

        assertThat(result).isSameAs(survey);
        verify(repository).save(survey);
    }

    @Test
    void getDTOById_shouldReturnDTO() {
        Survey survey = new Survey();
        SurveyResponseDTO dto = mock(SurveyResponseDTO.class);

        when(repository.findById(1L)).thenReturn(Optional.of(survey));
        when(mapper.SurveyEntityToResponseDto(survey)).thenReturn(dto);

        SurveyResponseDTO result = service.getDTOById(1L);

        assertThat(result).isSameAs(dto);
    }

    @Test
    void findAll_shouldReturnAllSurveys() {
        List<Survey> surveys = List.of(new Survey(), new Survey());
        when(repository.findAll()).thenReturn(surveys);

        List<Survey> result = service.findAll();

        assertThat(result).hasSize(2);
    }

    @Test
    void createCustomerSurvey_shouldCreateAndSaveSurveyAndUpdateOrderAndExpert() {
        SurveyCreationDTO creationDTO = new SurveyCreationDTO(4, "Good job");
        Survey survey = new Survey(4, "Good job");
        Survey savedSurvey = new Survey(4, "Good job");

        Order order = new Order();
        Expert expert = new Expert();
        expert.setSumPoints(10);
        expert.setJobDoneCount(5);

        Offer offer = new Offer();
        offer.setExpert(expert);

        order.setSelectedOffer(offer);

        SurveyResponseDTO expectedDTO = mock(SurveyResponseDTO.class);

        when(repository.save(any(Survey.class))).thenReturn(savedSurvey);
        when(orderService.findOrderById(1L)).thenReturn(order);
        when(mapper.SurveyEntityToResponseDto(savedSurvey)).thenReturn(expectedDTO);

        SurveyResponseDTO result = service.createCustomerSurvey(creationDTO, 1L);

        verify(validatorUtil).validate(creationDTO);
        verify(repository).save(any(Survey.class));
        verify(orderService).save(order);
        verify(expertService).save(expert);

        assertThat(order.getSurvey()).isNotNull();
        assertThat(expert.getSumPoints()).isEqualTo(14);  // 10 + 4
        assertThat(expert.getJobDoneCount()).isEqualTo(6); // 5 + 1
        assertThat(result).isSameAs(expectedDTO);
    }
}
