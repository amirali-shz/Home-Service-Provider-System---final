package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.CustomerServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.EmailService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.dto.CustomerCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.CustomerUpdateProfileDTO;
import org.example.homeServiceProviderSystemFinal.dto.UserResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.myExceptions.RepetitionException;
import org.example.homeServiceProviderSystemFinal.repository.CustomerRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CustomerServiceImpTest {

    @InjectMocks
    private CustomerServiceImp customerService;

    @Mock
    private CustomerRepository repository;
    @Mock
    private EmailService emailService;
    @Mock
    private Mapper mapper;
    @Mock
    private ValidatorUtil validatorUtil;
    @Mock
    private PersonService personService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    // تست متد findCustomerById
    @Test
    void testFindCustomerById_whenCustomerExists_returnsCustomer() {
        Customer customer = new Customer();
        customer.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(customer));

        Customer found = customerService.findCustomerById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
    }

    @Test
    void testFindCustomerById_whenCustomerDoesNotExist_throwsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> customerService.findCustomerById(1L));
    }

    // تست متد register
    @Test
    void testRegister_whenEmailExists_throwsRepetitionException() {
        CustomerCreationDTO dto = new CustomerCreationDTO("ali@gmail.com", "pass", "Ali", "Rezai");

        when(repository.findByEmail(dto.email())).thenReturn(Optional.of(new Customer()));

        assertThrows(RepetitionException.class, () -> customerService.register(dto));
    }

    @Test
    void testRegister_whenEmailNotExists_savesCustomerAndSendsEmail() {
        CustomerCreationDTO dto = new CustomerCreationDTO("ali@gmail.com", "pass", "Ali", "Rezai");

        when(repository.findByEmail(dto.email())).thenReturn(Optional.empty());
        Customer mapped = new Customer();
        when(mapper.createCustomerDtoToEntity(dto)).thenReturn(mapped);

        customerService.register(dto);

        verify(repository, times(1)).save(mapped);
        verify(emailService, times(1)).createAndSendVerificationMail(mapped);
    }

    // تست updateProfile
    @Test
    void testUpdateProfile_whenValidData_updatesFields() {
        Long customerId = 1L;
        Customer existing = new Customer();
        existing.setId(customerId);
        existing.setEmail("old@gmail.com");

        CustomerUpdateProfileDTO dto = new CustomerUpdateProfileDTO("Ali", "Reza", "new@gmail.com", "123");

        when(repository.findById(customerId)).thenReturn(Optional.of(existing));
        when(personService.findByEmail("new@gmail.com")).thenReturn(Optional.empty());

        when(repository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(mapper.customerEntityToResponseDto(any())).thenReturn(new UserResponseDTO());

        UserResponseDTO response = customerService.updateProfile(dto, customerId);

        assertNotNull(response);
        verify(repository).save(existing);
    }

    @Test
    void testUpdateProfile_whenEmailAlreadyExists_throwsException() {
        Long customerId = 1L;
        Customer existing = new Customer();
        existing.setId(customerId);
        existing.setEmail("old@gmail.com");

        CustomerUpdateProfileDTO dto = new CustomerUpdateProfileDTO(null, null, "duplicate@gmail.com", null);

        when(repository.findById(customerId)).thenReturn(Optional.of(existing));
        when(personService.findByEmail("duplicate@gmail.com")).thenReturn(Optional.of(new Customer()));

        assertThrows(RepetitionException.class, () -> customerService.updateProfile(dto, customerId));
    }

}
