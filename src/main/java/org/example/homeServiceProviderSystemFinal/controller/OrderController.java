package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.OrderService;
import org.example.homeServiceProviderSystemFinal.dto.OrderCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderFilterDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.OrderSummaryResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create/{subServiceId}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> createOrder(@PathVariable Long subServiceId,
                                              @AuthenticationPrincipal Person customer, @RequestBody OrderCreationDTO dto) {

        orderService.createOrder(dto, subServiceId,  customer.getId());
        return ResponseEntity.ok("Order created successfully. awaiting for expert offers.");
    }

    @GetMapping("/{id}")
    @PreAuthorize("permitAll()")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        OrderResponseDTO orderDTO = orderService.getOrderById(id);
        return ResponseEntity.ok(orderDTO);
    }

    @PutMapping("/start/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> makeOrderStarted(@PathVariable Long id) {
        orderService.makeOrderStarted(id);
        return ResponseEntity.ok("Order started successfully.");
    }

    @PutMapping("/done/{id}")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<String> setOrderStatusDone(@PathVariable Long id) {
        orderService.setOrderStatusDone(id);
        return ResponseEntity.ok("Order has done successfully.");
    }

    @GetMapping("/grade/{id}")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<String> getOrderGrade(@PathVariable Long id) {
        Integer grade = orderService.specificOrderGrade(id);
        return ResponseEntity.ok("Order graded " + grade + " successfully.");
    }

    @GetMapping("/customer-orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<Page<OrderResponseDTO>> getOrdersByCustomer(@AuthenticationPrincipal Person customer,
                                                                      Pageable pageable) {
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }
        Page<OrderResponseDTO> orders = orderService.getCustomerOrders((Customer) customer, pageable);
        return ResponseEntity.ok(orders);
    }

    @PostMapping("/filter")
    @PreAuthorize("hasRole('MANAGER')")
    public ResponseEntity<Page<OrderSummaryResponseDTO>> filterOrders(@RequestBody OrderFilterDTO filterDTO, Pageable pageable) {
        Page<OrderSummaryResponseDTO> filteredOrders = orderService.filterOrders(filterDTO, pageable);
        return ResponseEntity.ok(filteredOrders);
    }
}
