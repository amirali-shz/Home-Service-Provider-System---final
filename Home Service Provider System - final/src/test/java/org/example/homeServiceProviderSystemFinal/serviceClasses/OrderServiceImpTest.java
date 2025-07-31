package org.example.homeServiceProviderSystemFinal.serviceClasses;


import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.OrderServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.CustomerService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SubServiceService;
import org.example.homeServiceProviderSystemFinal.dto.OrderCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OrderRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class OrderServiceImpTest {

    @Mock private OrderRepository repository;
    @Mock private SubServiceService subServiceService;
    @Mock private ValidatorUtil validatorUtil;
    @Mock private CustomerService customerService;
    @Mock private Mapper mapper;

    @InjectMocks
    private OrderServiceImp orderService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_shouldCallRepositorySave() {
        Order order = new Order();
        orderService.save(order);
        verify(repository).save(order);
    }

    @Test
    void findOrderById_shouldReturnOrder_whenFound() {
        Order order = new Order();
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        Order found = orderService.findOrderById(1L);
        assertThat(found).isEqualTo(order);
    }

    @Test
    void findOrderById_shouldThrowNotFoundException_whenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> orderService.findOrderById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Order not found");
    }

    @Test
    void getOrderById_shouldReturnDTO_whenOrderExists() {
        Order order = new Order();
        OrderResponseDTO dto = mock(OrderResponseDTO.class);
        when(repository.findById(1L)).thenReturn(Optional.of(order));
        when(mapper.OrderEntityToResponseDto(order)).thenReturn(dto);

        OrderResponseDTO result = orderService.getOrderById(1L);
        assertThat(result).isEqualTo(dto);
    }

    @Test
    void deleteOrderById_shouldCallRepositoryDelete() {
        orderService.deleteOrderById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void createOrder_shouldValidateAndSave() {
        OrderCreationDTO dto = mock(OrderCreationDTO.class);
        Order order = new Order();
        Customer customer = new Customer();
        SubService subService = new SubService();

        when(mapper.createOrderDtoToEntity(dto)).thenReturn(order);
        when(customerService.findCustomerById(2L)).thenReturn(customer);
        when(subServiceService.findSubServiceById(3L)).thenReturn(subService);

        orderService.createOrder(dto, 3L, 2L);

        verify(validatorUtil).validate(dto);
        verify(repository).save(order);
        assertThat(order.getCustomer()).isEqualTo(customer);
        assertThat(order.getSubService()).isEqualTo(subService);
    }

    @Test
    void setOrderStatusDone_shouldSetStatusDone_whenOrderStarted() {
        Order order = new Order();
        order.setStatus(OrderStatus.STARTED);
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        orderService.setOrderStatusDone(1L);

        assertThat(order.getStatus()).isEqualTo(OrderStatus.DONE);
        verify(repository).save(order);
    }

    @Test
    void setOrderStatusDone_shouldThrowAccessDenied_whenStatusNotStarted() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_FOR_EXPERT_OFFER);
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.setOrderStatusDone(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Order is not started yet so you can not set it done!");
    }

    @Test
    void makeOrderStarted_shouldThrowAccessDenied_whenStatusIsPendingForExpertOffer() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_FOR_EXPERT_OFFER);
        when(repository.findById(1L)).thenReturn(Optional.of(order));

        assertThatThrownBy(() -> orderService.makeOrderStarted(1L))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("This order can not be started!");
    }


    @Test
    void specificOrderGrade_shouldReturnGrade() {
        // Mock کردن order و survey
        Order mockOrder = mock(Order.class);
        var mockSurvey = mock(Survey.class); // فرض بر این است کلاس Survey موجود است.

        when(repository.findById(1L)).thenReturn(Optional.of(mockOrder));
        when(mockOrder.getSurvey()).thenReturn(mockSurvey);
        when(mockSurvey.getGrade()).thenReturn(5);

        Integer grade = orderService.specificOrderGrade(1L);

        assertThat(grade).isEqualTo(5);
    }

}
