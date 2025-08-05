package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.OrderServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.CustomerService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SubServiceService;
import org.example.homeServiceProviderSystemFinal.dto.OrderCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderFilterDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSummaryResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.FinancialException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OrderRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceImpTest {

    private OrderRepository orderRepository;
    private SubServiceService subServiceService;
    private CustomerService customerService;
    private Mapper mapper;
    private OrderServiceImp orderService;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        subServiceService = mock(SubServiceService.class);
        ValidatorUtil validatorUtil = mock(ValidatorUtil.class);
        customerService = mock(CustomerService.class);
        mapper = mock(Mapper.class);

        orderService = new OrderServiceImp(orderRepository, subServiceService, validatorUtil, customerService, mapper);
    }

    @Test
    void testCreateOrderSuccessfully() {
        OrderCreationDTO dto = new OrderCreationDTO("desc", 150.0, ZonedDateTime.now().plusDays(1), null);
        SubService subService = new SubService();
        subService.setBasePrice(100.0);
        Customer customer = new Customer();
        Order orderEntity = new Order();

        when(subServiceService.findSubServiceById(anyLong())).thenReturn(subService);
        when(customerService.findCustomerById(anyLong())).thenReturn(customer);
        when(mapper.createOrderDtoToEntity(dto)).thenReturn(orderEntity);

        orderService.createOrder(dto, 1L, 1L);

        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).save(captor.capture());
        Order savedOrder = captor.getValue();

        assertEquals(customer, savedOrder.getCustomer());
        assertEquals(subService, savedOrder.getSubService());
    }

    @Test
    void testCreateOrderThrowsFinancialExceptionWhenPriceLowerThanBase() {
        OrderCreationDTO dto = new OrderCreationDTO("desc", 50.0, ZonedDateTime.now().plusDays(1), null);
        SubService subService = new SubService();
        subService.setBasePrice(100.0);

        when(subServiceService.findSubServiceById(anyLong())).thenReturn(subService);

        FinancialException thrown = assertThrows(FinancialException.class, () -> {
            orderService.createOrder(dto, 1L, 1L);
        });
        assertTrue(thrown.getMessage().contains("Offered price must be either equal or more than service base price"));
    }

    @Test
    void testFindOrderByIdSuccess() {
        Order order = new Order();
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        Order found = orderService.findOrderById(1L);

        assertEquals(order, found);
    }

    @Test
    void testFindOrderByIdThrowsNotFoundException() {
        when(orderRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> orderService.findOrderById(1L));
    }

    @Test
    void testMakeOrderStartedSuccess() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_FOR_COMING_EXPERT);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.makeOrderStarted(1L);

        assertEquals(OrderStatus.STARTED, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void testMakeOrderStartedThrowsAccessDenied() {
        Order order = new Order();
        order.setStatus(OrderStatus.DONE);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () -> orderService.makeOrderStarted(1L));
    }

    @Test
    void testSetOrderStatusDoneSuccess() {
        Order order = new Order();
        order.setStatus(OrderStatus.STARTED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        orderService.setOrderStatusDone(1L);

        assertEquals(OrderStatus.DONE, order.getStatus());
        verify(orderRepository).save(order);
    }

    @Test
    void testSetOrderStatusDoneThrowsAccessDenied() {
        Order order = new Order();
        order.setStatus(OrderStatus.PENDING_FOR_COMING_EXPERT);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

        assertThrows(AccessDeniedException.class, () -> orderService.setOrderStatusDone(1L));
    }

    @Test
    void testFilterOrdersThrowsIfStartDateAfterEndDate() {
        ZonedDateTime start = ZonedDateTime.now().plusDays(2);
        ZonedDateTime end = ZonedDateTime.now().plusDays(1);
        OrderFilterDTO filterDTO = new OrderFilterDTO(null, start, end, null);

        assertThrows(RuntimeException.class, () -> orderService.filterOrders(filterDTO, PageRequest.of(0, 10)));
    }

    @Test
    void testFilterOrdersReturnsPage() {
        OrderFilterDTO filterDTO = new OrderFilterDTO(OrderStatus.PENDING_FOR_COMING_EXPERT, null, null, null);
        Order order = new Order();
        List<Order> orders = List.of(order);
        Page<Order> orderPage = new PageImpl<>(orders);

        when(orderRepository.findAll(
                Mockito.<org.springframework.data.jpa.domain.Specification<Order>>any(),
                Mockito.<org.springframework.data.domain.Pageable>any()
        )).thenReturn(orderPage);

        when(mapper.OrderEntityToSummaryDto(order)).thenReturn(mock(OrderSummaryResponseDTO.class));

        Page<OrderSummaryResponseDTO> result = orderService.filterOrders(filterDTO, PageRequest.of(0, 10));

        assertEquals(1, result.getTotalElements());
    }

}
