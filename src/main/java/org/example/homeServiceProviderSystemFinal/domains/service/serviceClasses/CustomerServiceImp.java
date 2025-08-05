package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;


import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.CustomerService;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Consumer;

@Service
@Transactional
public class CustomerServiceImp
        implements CustomerService {

    private final Mapper mapper;
    private final EmailService emailService;
    private final CustomerRepository repository;
    private final PersonService personService;
    private final ValidatorUtil validatorUtil;
    private final PasswordEncoder passwordEncoder;

    public CustomerServiceImp(Mapper mapper, EmailService emailService, CustomerRepository repository,
                              PersonService personService, ValidatorUtil validatorUtil, PasswordEncoder passwordEncoder) {
        this.mapper = mapper;
        this.emailService = emailService;
        this.repository = repository;
        this.personService = personService;
        this.validatorUtil = validatorUtil;
        this.passwordEncoder = passwordEncoder;
    }

//CRUD Methods

    @Override
    public void saveCustomer(Customer customer) {
        repository.save(customer);
    }

    @Override
    public Customer findCustomerById(Long customerId) {
        return repository.findById(customerId).orElseThrow(() -> new NotFoundException("customer not found!"));
    }

    //SPECIFIC SERVICE METHODS

    @Override
    public void register(CustomerCreationDTO customerCreationDTO) {
        validatorUtil.validate(customerCreationDTO);

        if (repository.findByEmail(customerCreationDTO.email()).isPresent()) {
            throw new RepetitionException("Email already exists");
        }
        Customer customer = mapper.createCustomerDtoToEntity(customerCreationDTO);
        customer.setPersonRole(Role.CUSTOMER);
        customer.setEnabled(false);
        saveCustomer(customer);
        emailService.createAndSendVerificationMail(customer);
    }

    @Override
    public UserResponseDTO updateProfile(CustomerUpdateProfileDTO dto, Long customerId) {
        Customer found = findCustomerById(customerId);
        validatorUtil.validate(dto);
        String newEmail = dto.email();
        if (newEmail != null && !newEmail.equalsIgnoreCase(found.getEmail())) {
            if (personService.findByEmail(newEmail).isPresent()) {
                throw new RepetitionException("Email already exists");
            }
            found.setEmail(newEmail);
        }
        updateFieldIfPresent(passwordEncoder.encode(dto.password()), found::setPassword);
        updateFieldIfPresent(dto.firstName(), found::setFirstName);
        updateFieldIfPresent(dto.lastName(), found::setLastName);
        return mapper.customerEntityToResponseDto(repository.save(found));
    }

    @Override
    public <T> void updateFieldIfPresent(T newValue, Consumer<T> setter) {
        if (newValue != null) {
            setter.accept(newValue);
        }
    }

}
