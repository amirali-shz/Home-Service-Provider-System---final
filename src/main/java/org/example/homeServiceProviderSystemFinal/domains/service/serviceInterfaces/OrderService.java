package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.dto.OrderCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderFilterDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSummaryResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Set;

public interface OrderService {

    OrderResponseDTO getOrderById(Long orderId);

    void deleteOrderById(Long orderId);

    void createOrder(OrderCreationDTO orderCreationDTO, Long serviceId, Long customerId);

    Order findOrderById(Long OrderId);

    void save(Order order);

    void setOrderStatusDone(Long orderId);

    void makeOrderStarted(Long orderId);

    Integer specificOrderGrade(Long orderId);

    Page<OrderResponseDTO> getCustomerOrders(Customer customer, Pageable pageable);

    Page<OrderSummaryResponseDTO> filterOrders(OrderFilterDTO filterDTO, Pageable pageable);
}
