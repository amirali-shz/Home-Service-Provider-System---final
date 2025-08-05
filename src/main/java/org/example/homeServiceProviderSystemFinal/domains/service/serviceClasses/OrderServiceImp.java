package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.OrderStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.CustomerService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SubServiceService;
import org.example.homeServiceProviderSystemFinal.dto.OrderCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderFilterDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSummaryResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.FinancialException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.OrderRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderServiceImp implements OrderService {

    private final OrderRepository repository;
    private final SubServiceService subServiceService;
    private final ValidatorUtil validatorUtil;
    private final CustomerService customerService;
    private final Mapper mapper;

    //CRUD Methods

    @Override
    public void save(Order order) {
        repository.save(order);
    }

    @Override
    public Order findOrderById(Long OrderId) {
        return repository.findById(OrderId).orElseThrow(() -> new NotFoundException("Order not found"));
    }

    @Override
    public OrderResponseDTO getOrderById(Long orderId) {
        Order foundOrder = repository.findById(orderId).orElseThrow(() -> new NotFoundException("Order not found"));
        return mapper.OrderEntityToResponseDto(foundOrder);
    }

    @Override
    public void deleteOrderById(Long orderId) {
        repository.deleteById(orderId);
    }

    //SPECIFIC Methods

    @Override
    public void createOrder(OrderCreationDTO orderCreationDTO, Long serviceId, Long customerId) {
        validatorUtil.validate(orderCreationDTO);
        SubService foundService = subServiceService.findSubServiceById(serviceId);
        checkOrderPriceThanServicePrice(orderCreationDTO, foundService);
        Order order = mapper.createOrderDtoToEntity(orderCreationDTO);
        Customer customer = customerService.findCustomerById(customerId);
        order.setCustomer(customer);
        order.setSubService(foundService);
        save(order);
    }

    private void checkOrderPriceThanServicePrice(OrderCreationDTO orderCreationDTO, SubService foundService) {
        if (orderCreationDTO.offeredPrice() < foundService.getBasePrice()) {
            throw new FinancialException("Your Offered price must be either equal or more than service base price!");
        }
    }

    @Override
    public void makeOrderStarted(Long orderId) {
        Order found = findOrderById(orderId);
        if (!found.getStatus().equals(OrderStatus.PENDING_FOR_COMING_EXPERT)) {
            throw new AccessDeniedException("This order can not be started because you didn't choose any offer!");
        }
        found.setStatus(OrderStatus.STARTED);
        save(found);
    }

    @Override
    public void setOrderStatusDone(Long orderId) {
        Order found = findOrderById(orderId);
        if (!found.getStatus().equals(OrderStatus.STARTED)) {
            throw new AccessDeniedException("Order is not started yet so you can not set it as done-order!");
        }
        found.setStatus(OrderStatus.DONE);
        save(found);
    }


    @Override
    public Integer specificOrderGrade(Long orderId) {
        Order foundOrder = findOrderById(orderId);
        return foundOrder.getSurvey().getGrade();
    }

    @Override
    public Page<OrderResponseDTO> getCustomerOrders(Customer customer, Pageable pageable) {
        Page<Order> ordersPage = repository.findOrdersByCustomer(customer, pageable);
        return ordersPage.map(mapper::OrderEntityToResponseDto);
    }


    //filter order methods

    @Override
    public Page<OrderSummaryResponseDTO> filterOrders(OrderFilterDTO filterDTO, Pageable pageable) {
        if (filterDTO.startDate() != null && filterDTO.endDate() != null && filterDTO.startDate().isAfter(filterDTO.endDate())) {
            throw new RuntimeException("the start date cannot be after end date!");
        }

        Specification<Order> spec = buildOrderSpecification(filterDTO);
        Page<Order> filteredOrders = repository.findAll(spec, pageable);
        return filteredOrders.map(mapper::OrderEntityToSummaryDto);
    }

    private Specification<Order> buildOrderSpecification(OrderFilterDTO filterDTO) {
        Specification<Order> spec = (root, query, cb) -> cb.conjunction();

        if (filterDTO.status() != null) {
            spec = spec.and(hasStatus(filterDTO.status()));
        }

        if (filterDTO.startDate() != null && filterDTO.endDate() != null) {
            spec = spec.and(isBetweenDates(filterDTO.startDate(), filterDTO.endDate()));
        }

        if (filterDTO.subServiceId() != null) {
            spec = spec.and(hasSubServiceId(filterDTO.subServiceId()));
        }

        return spec;
    }

    private Specification<Order> hasStatus(OrderStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private Specification<Order> isBetweenDates(ZonedDateTime start, ZonedDateTime end) {
        return (root, query, cb) -> cb.between(root.get("registrationDateAndTime"), start, end);
    }

    private Specification<Order> hasSubServiceId(Long subServiceId) {
        return (root, query, cb) -> cb.equal(root.get("subService").get("id"), subServiceId);
    }

    private Set<OrderSummaryResponseDTO> mapToSummaryDTOSet(List<Order> orders) {
        return orders.stream()
                .map(mapper::OrderEntityToSummaryDto)
                .collect(Collectors.toSet());
    }


}
