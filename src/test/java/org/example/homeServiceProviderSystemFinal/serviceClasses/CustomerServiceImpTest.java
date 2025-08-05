package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CustomerServiceImpTest {

    private Mapper mapper;
    private EmailService emailService;
    private CustomerRepository repository;
    private PersonService personService;
    private ValidatorUtil validatorUtil;
    private PasswordEncoder passwordEncoder;
    private CustomerServiceImp customerService;

    @BeforeEach
    void setUp() {
        mapper = mock(Mapper.class);
        emailService = mock(EmailService.class);
        repository = mock(CustomerRepository.class);
        personService = mock(PersonService.class);
        validatorUtil = mock(ValidatorUtil.class);
        passwordEncoder = mock(PasswordEncoder.class);
        customerService = new CustomerServiceImp(mapper, emailService, repository, personService, validatorUtil, passwordEncoder);
    }

    @Test
    void register_shouldCreateCustomerAndSendVerificationEmail() {
        CustomerCreationDTO dto = new CustomerCreationDTO("Ali", "Ahmadi", "ali@example.com", "password1");
        when(repository.findByEmail(dto.email())).thenReturn(Optional.empty());
        Customer customer = new Customer();
        when(mapper.createCustomerDtoToEntity(dto)).thenReturn(customer);

        customerService.register(dto);

        assertFalse(customer.isEnabled());
        assertEquals(Role.CUSTOMER, customer.getPersonRole());
        verify(repository).save(customer);
        verify(emailService).createAndSendVerificationMail(customer);
        verify(validatorUtil).validate(dto);
    }

    @Test
    void register_shouldThrowExceptionIfEmailExists() {
        CustomerCreationDTO dto = new CustomerCreationDTO("Ali", "Ahmadi", "used@example.com", "password1");
        when(repository.findByEmail(dto.email())).thenReturn(Optional.of(new Customer()));

        assertThrows(RepetitionException.class, () -> customerService.register(dto));
    }

    @Test
    void findCustomerById_shouldReturnCustomerIfExists() {
        Customer customer = new Customer();
        when(repository.findById(1L)).thenReturn(Optional.of(customer));

        Customer result = customerService.findCustomerById(1L);
        assertEquals(customer, result);
    }

    @Test
    void findCustomerById_shouldThrowExceptionIfNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> customerService.findCustomerById(1L));
    }

    @Test
    void updateProfile_shouldUpdateAllFieldsWithEncodedPassword() {
        CustomerUpdateProfileDTO dto = new CustomerUpdateProfileDTO("NewFirst", "NewLast", "new@example.com", "newPass1");
        Customer customer = new Customer();
        customer.setEmail("old@example.com");

        when(repository.findById(1L)).thenReturn(Optional.of(customer));
        when(personService.findByEmail("new@example.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("newPass1")).thenReturn("encodedPass");

        UserResponseDTO response = new UserResponseDTO( 1L, "NewFirst", "NewLast", "new@example.com");
        when(mapper.customerEntityToResponseDto(customer)).thenReturn(response);
        when(repository.save(customer)).thenReturn(customer);

        UserResponseDTO result = customerService.updateProfile(dto, 1L);

        assertEquals("new@example.com", customer.getEmail());
        assertEquals("NewFirst", customer.getFirstName());
        assertEquals("NewLast", customer.getLastName());
        assertEquals("encodedPass", customer.getPassword());

        assertEquals("new@example.com", result.getEmail());
        verify(validatorUtil).validate(dto);
    }

    @Test
    void updateProfile_shouldThrowIfEmailAlreadyExists() {
        CustomerUpdateProfileDTO dto = new CustomerUpdateProfileDTO(null, null, "used@example.com", null);
        Customer customer = new Customer();
        customer.setEmail("old@example.com");

        when(repository.findById(1L)).thenReturn(Optional.of(customer));
        when(personService.findByEmail("used@example.com")).thenReturn(Optional.of(new Customer()));

        assertThrows(RepetitionException.class, () -> customerService.updateProfile(dto, 1L));
    }

    @Test
    void updateFieldIfPresent_shouldUpdateIfValueNotNull() {
        final String[] value = {"old"};
        customerService.updateFieldIfPresent("new", v -> value[0] = v);
        assertEquals("new", value[0]);
    }


    @Test
    void updateFieldIfPresent_shouldUpdatePasswordCorrectly() {
        Customer customer = new Customer();
        customerService.updateFieldIfPresent("newPassword123", customer::setPassword);
        assertEquals("newPassword123", customer.getPassword());
    }


}
