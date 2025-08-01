package org.example.homeServiceProviderSystemFinal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.CustomerService;
import org.example.homeServiceProviderSystemFinal.dto.*;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;
    private final Mapper mapper;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid CustomerCreationDTO dto) {
        customerService.register(dto);
        return ResponseEntity.ok("Customer registered successfully");
    }

    @PreAuthorize("hasRole('CUSTOMER')")
    @PutMapping("/update")
    public ResponseEntity<UserResponseDTO> updateProfile(@AuthenticationPrincipal Person customer,
                                                @RequestBody @Valid CustomerUpdateProfileDTO dto) {
        UserResponseDTO userResponseDTO = customerService.updateProfile(dto, customer.getId());
        return ResponseEntity.ok(userResponseDTO);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getCustomerById(@PathVariable Long id) {
        Customer customer = customerService.findCustomerById(id);
        return ResponseEntity.ok(mapper.customerEntityToResponseDto(customer));
    }

}
