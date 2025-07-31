package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;


import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.BaseUserService.BaseUserService;
import org.example.homeServiceProviderSystemFinal.dto.*;
import org.springframework.transaction.annotation.Transactional;


public interface CustomerService extends BaseUserService<Customer, CustomerCreationDTO> {

    void saveCustomer(Customer customer);

    Customer findCustomerById(Long customerId);

    @Transactional
    UserResponseDTO updateProfile(CustomerUpdateProfileDTO dto, Long customerId);
}
