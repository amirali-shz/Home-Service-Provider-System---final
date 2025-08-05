package org.example.homeServiceProviderSystemFinal.util;


import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.address.Address;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.*;
import org.example.homeServiceProviderSystemFinal.domains.entity.feedback.Survey;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Order;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Manager;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.dto.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class Mapper {

    private final PasswordEncoder passwordEncoder;

    public Customer createCustomerDtoToEntity(CustomerCreationDTO customerCreationDTO) {
        return Customer.builder()
                .firstName(customerCreationDTO.firstName())
                .lastName(customerCreationDTO.lastName())
                .email(customerCreationDTO.email())
                .password(passwordEncoder.encode(customerCreationDTO.password()))
                .registrationDateAndTime(ZonedDateTime.now())
                .wallet(new Wallet())
                .build();
    }

    public UserResponseDTO customerEntityToResponseDto(Customer customer) {
        return new UserResponseDTO(customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail());
    }

    public Expert createExpertDtoToEntity(ExpertCreationDTO expertCreationDTO) {
        return Expert.builder()
                .firstName(expertCreationDTO.firstName())
                .lastName(expertCreationDTO.lastName())
                .email(expertCreationDTO.email())
                .password(passwordEncoder.encode(expertCreationDTO.password()))
                .image(expertCreationDTO.image())
                .registrationDateAndTime(ZonedDateTime.now())
                .sumPoints(0)
                .jobDoneCount(0)
                .accountStatus(AccountStatus.NEW)
                .wallet(new Wallet())
                .build();
    }

    public UserResponseDTO expertEntityToResponseDto(Expert expert) {
        return new UserResponseDTO(expert.getId(),
                expert.getFirstName(),
                expert.getLastName(),
                expert.getEmail());
    }

    public Manager createManagerDtoToEntity(ManagerCreationDTO managerCreationDTO) {
        return Manager.builder()
                .firstName(managerCreationDTO.firstName())
                .lastName(managerCreationDTO.lastName())
                .email(managerCreationDTO.email())
                .password(passwordEncoder.encode(managerCreationDTO.password()))
                .registrationDateAndTime(ZonedDateTime.now())
                .personRole(Role.MANAGER)
                .build();
    }

    public Offer createOfferDtoToEntity(OfferCreationDTO offerCreationDTO) {
        return Offer.builder()
                .offeredPrice(offerCreationDTO.offeredPrice())
                .createdAt(LocalDateTime.now())
                .offeredStartTime(offerCreationDTO.offeredStartTime())
                .offeredEndTime(offerCreationDTO.offeredEndTime())
                .offeredStatus(OfferStatus.PENDING)
                .build();
    }

    public Order createOrderDtoToEntity(OrderCreationDTO orderCreationDTO) {
        return Order.builder()
                .description(orderCreationDTO.description())
                .offeredPrice(orderCreationDTO.offeredPrice())
                .creationDateAndTime(ZonedDateTime.now())
                .orderStartDateAndTime(orderCreationDTO.startDateAndTime())
                .address(CreateAddressDtoToEntity(orderCreationDTO.address()))
                .status(OrderStatus.PENDING_FOR_EXPERT_OFFER)
                .build();
    }

    public SubService createSubServiceDtoToEntity(SubServiceCreationDTO subServiceCreationDTO) {
        return SubService.builder()
                .name(subServiceCreationDTO.name())
                .description(subServiceCreationDTO.description())
                .basePrice(subServiceCreationDTO.basePrice())
                .build();
    }

    public static SubServiceResponseDTO SubServiceEntityToResponseDto(SubService subService) {
        return new SubServiceResponseDTO(
                subService.getId(),
                subService.getName(),
                subService.getDescription(),
                subService.getBasePrice(),
                subService.getParentService().getId(),
                subService.getParentService().getName()
        );
    }

    public static Address CreateAddressDtoToEntity(AddressCreationDTO dto) {
        return Address.builder()
                .province(dto.province())
                .city(dto.city())
                .region(dto.region())
                .detail(dto.detail())
                .build();
    }

    public OrderResponseDTO OrderEntityToResponseDto(Order order) {
        return new OrderResponseDTO(
                order.getId(),
                order.getDescription(),
                order.getOfferedPrice(),
                order.getOrderStartDateAndTime(),
                order.getCustomer().getFirstName(),
                order.getCustomer().getLastName(),
                order.getSubService().getId(),
                order.getSubService().getName()
        );
    }

    public List<OrderResponseDTO> orderToDTOList(List<Order> orders) {
        return orders.stream().map(this::OrderEntityToResponseDto).collect(Collectors.toList());
    }

    public OfferResponseDTO toOfferResponseDTO(Offer offer) {
        return new OfferResponseDTO(
                offer.getId(),
                offer.getOfferedPrice(),
                offer.getOfferedStartTime(),
                offer.getOfferedEndTime(),
                offer.getExpert().getLastName()
        );
    }

    public List<OfferResponseDTO> toDTOList(List<Offer> offers) {
        return offers.stream().map(this::toOfferResponseDTO).collect(Collectors.toList());
    }

    public SurveyResponseDTO SurveyEntityToResponseDto(Survey survey) {
        return new SurveyResponseDTO(
                survey.getOpinion(),
                survey.getGrade()
        );
    }

    public List<SurveyResponseDTO> survayToDTOList(List<Survey> surveys) {
        return surveys.stream().map(this::SurveyEntityToResponseDto).collect(Collectors.toList());
    }

    public OrderSummaryResponseDTO OrderEntityToSummaryDto(Order order) {
        return new OrderSummaryResponseDTO(
                order.getId(),
                order.getDescription(),
                order.getOfferedPrice(),
                order.getCreationDateAndTime(),
                order.getStatus(),
                order.getSubService().getName()
        );
    }

    public List<PersonResponseDTO> personToDtoList(List<Person> people) {
        return people.stream()
                .map(this::personEntityToResponseDto)
                .toList();
    }

    public PersonResponseDTO personEntityToResponseDto(Person person) {
        String fullName = person.getFirstName() + " " + person.getLastName();
        String role = person.getPersonRole().name();
        Integer rate = null;
        List<String> services = List.of();

        if (person instanceof Expert expert) {
            rate = expert.getSumPoints();
            services = expert.getSubServices() != null
                    ? expert.getSubServices().stream().map(SubService::getName).toList()
                    : List.of();
        }

        return PersonResponseDTO.builder()
                .id(person.getId())
                .fullName(fullName)
                .email(person.getEmail())
                .role(role)
                .rate(rate)
                .services(services)
                .build();
    }

    public OrderSecondResponseDTO fullOrderToDTO(Order order) {
        return new OrderSecondResponseDTO(
                order.getId(),
                order.getDescription(),
                order.getSelectedOffer() != null ? order.getSelectedOffer().getOfferedPrice() : null,
                order.getOrderStartDateAndTime(),
                order.getCustomer() != null ? order.getCustomer().getFirstName() : null,
                order.getCustomer() != null ? order.getCustomer().getLastName() : null,
                order.getSubService() != null ? String.valueOf(order.getSubService().getId()) : null,
                order.getSubService() != null ? order.getSubService().getName() : null,
                order.getSelectedOffer() != null ? order.getSelectedOffer().getId() : null,
                order.getSurvey() != null ? order.getSurvey().getGrade() : null
        );
    }

    public OrderSecondResponseDTO limitedOrderToDTO(Order order) {
        return new OrderSecondResponseDTO(
                order.getId(),
                order.getDescription(),
                null,
                order.getOrderStartDateAndTime(),
                null,
                null,
                order.getSubService() != null ? String.valueOf(order.getSubService().getId()) : null,
                order.getSubService() != null ? order.getSubService().getName() : null,
                null,
                null
        );
    }


}

