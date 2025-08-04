package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.AccountStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.ActivityStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.OfferServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.dto.OfferCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OfferResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.FinancialException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OfferRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.*;

public class OfferServiceImpTest {

    @Mock private OfferRepository offerRepository;
    @Mock private OrderService orderService;
    @Mock private ExpertService expertService;
    @Mock private ValidatorUtil validatorUtil;
    @Mock private Mapper mapper;

    @InjectMocks
    private OfferServiceImp offerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createOffer_shouldThrowFinancialException_whenPriceIsBelowBase() {
        OfferCreationDTO dto = new OfferCreationDTO(50.0, null, null, null);
        SubService subService = new SubService();
        subService.setBasePrice(100.0);

        Order order = new Order();
        order.setSubService(subService);

        when(orderService.findOrderById(1L)).thenReturn(order);

        assertThatThrownBy(() -> offerService.createOffer(dto, 1L, 1L))
                .isInstanceOf(FinancialException.class)
                .hasMessageContaining("The offered price must be greater than sub-service base price!");
    }

    @Test
    void createOffer_shouldSaveAndReturnDTO_whenValid() {
        // Arrange
        OfferCreationDTO dto = new OfferCreationDTO(
                200.0,
                LocalDateTime.now().plusDays(1),
                LocalDateTime.now().plusDays(2),
                60
        );

        SubService subService = new SubService();
        subService.setBasePrice(100.0);

        Order order = new Order();
        order.setSubService(subService);
        order.setOffers(new HashSet<>());

        Expert expert = new Expert();
        expert.setActivityStatus(ActivityStatus.INACTIVE);  // مقداردهی ضروری
        expert.setAccountStatus(AccountStatus.APPROVED);    // مقداردهی ضروری

        Offer offer = new Offer();
        Offer savedOffer = new Offer();

        OfferResponseDTO expectedDTO = mock(OfferResponseDTO.class);

        when(orderService.findOrderById(1L)).thenReturn(order);
        when(expertService.findExpertById(2L)).thenReturn(expert);
        when(mapper.createOfferDtoToEntity(dto)).thenReturn(offer);
        when(offerRepository.save(offer)).thenReturn(savedOffer);
        when(mapper.toOfferResponseDTO(savedOffer)).thenReturn(expectedDTO);

        // Act
        OfferResponseDTO result = offerService.createOffer(dto, 1L, 2L);

        // Assert
        verify(validatorUtil).validate(dto);
        verify(orderService).save(order);
        assertThat(result).isEqualTo(expectedDTO);

        // چک اینکه پیشنهاد به اوردر اضافه شده
        assertTrue(order.getOffers().contains(offer));
        // چک وضعیت اوردر به درستی تغییر کرده
        assertEquals(OrderStatus.PENDING_FOR_EXPERT_SELECTING, order.getStatus());
    }



    @Test
    void findOfferById_shouldReturnOffer_whenFound() {
        Offer offer = new Offer();
        offer.setId(1L);
        when(offerRepository.findById(1L)).thenReturn(Optional.of(offer));
        Offer result = offerService.findOfferById(1L);
        assertThat(result).isEqualTo(offer);
    }

    @Test
    void findOfferById_shouldThrowException_whenNotFound() {
        when(offerRepository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> offerService.findOfferById(1L))
                .isInstanceOf(NotFoundException.class);
    }

    @Test
    void showOfferedOrdersList_shouldThrowAccessDenied_whenExpertNotApproved() {
        Expert expert = new Expert();
        Pageable pageable = null;
        expert.setAccountStatus(AccountStatus.WAITING_TO_APPROVE);
        expert.setActivityStatus(ActivityStatus.INACTIVE);

        when(expertService.findExpertById(1L)).thenReturn(expert);

        assertThatThrownBy(() -> offerService.showOfferedOrdersList(1L, pageable))
                .isInstanceOf(AccessDeniedException.class);
    }

}
