package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.AccountStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.ActivityStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.ExpertServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.EmailService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.dto.ExpertCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ExpertUpdateProfileDTO;
import org.example.homeServiceProviderSystemFinal.dto.UserResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.RepetitionException;
import org.example.homeServiceProviderSystemFinal.repository.ExpertRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpertServiceImpTest {

    private ExpertServiceImp expertService;
    private ExpertRepository repository;
    private EmailService emailService;
    private PersonService personService;
    private Mapper mapper;
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void setUp() {
        repository = mock(ExpertRepository.class);
        emailService = mock(EmailService.class);
        personService = mock(PersonService.class);
        ValidatorUtil validatorUtil = mock(ValidatorUtil.class);
        mapper = mock(Mapper.class);
        passwordEncoder = mock(PasswordEncoder.class);
        expertService = new ExpertServiceImp(mapper, repository, emailService, personService, validatorUtil, passwordEncoder);
    }

    @Test
    void testRegisterExpertSuccessfully() {
        ExpertCreationDTO dto = new ExpertCreationDTO("Ali", "Rezaei", "ali@example.com", "Pass1234", new byte[300000]);
        Expert expert = new Expert();
        when(mapper.createExpertDtoToEntity(dto)).thenReturn(expert);
        when(repository.findByEmail(dto.email())).thenReturn(Optional.empty());

        expertService.register(dto);

        verify(repository, times(1)).save(expert);
        verify(emailService, times(1)).createAndSendVerificationMail(expert);
    }

    @Test
    void testRegisterExpertThrowsRepetitionException() {
        ExpertCreationDTO dto = new ExpertCreationDTO("Ali", "Rezaei", "ali@example.com", "Pass1234", new byte[300000]);
        when(repository.findByEmail(dto.email())).thenReturn(Optional.of(new Expert()));

        assertThrows(RepetitionException.class, () -> expertService.register(dto));
    }

    @Test
    void testUpdateProfileSuccessfully() {
        Long expertId = 1L;
        Expert expert = new Expert();
        expert.setActivityStatus(ActivityStatus.INACTIVE);
        expert.setEmail("old@example.com");
        ExpertUpdateProfileDTO dto = new ExpertUpdateProfileDTO("new@example.com", "NewPass123", new byte[300000]);
        UserResponseDTO expectedResponse = new UserResponseDTO(1L,"Ali", "Rezaei", "new@example.com");

        when(repository.findById(expertId)).thenReturn(Optional.of(expert));
        when(personService.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(dto.password())).thenReturn("encodedPass");
        when(repository.save(any())).thenReturn(expert);
        when(mapper.expertEntityToResponseDto(expert)).thenReturn(expectedResponse);

        UserResponseDTO result = expertService.updateProfile(dto, expertId);

        assertEquals(expectedResponse.getEmail(), result.getEmail());
        assertEquals(AccountStatus.WAITING_TO_APPROVE, expert.getAccountStatus());
    }

    @Test
    void testUpdateProfileThrowsWhenEmailExists() {
        Long expertId = 1L;
        Expert expert = new Expert();
        expert.setActivityStatus(ActivityStatus.INACTIVE);
        expert.setEmail("old@example.com");
        ExpertUpdateProfileDTO dto = new ExpertUpdateProfileDTO("new@example.com", "NewPass123", new byte[300000]);

        when(repository.findById(expertId)).thenReturn(Optional.of(expert));
        when(personService.findByEmail(dto.email())).thenReturn(Optional.of(new Expert()));

        assertThrows(RepetitionException.class, () -> expertService.updateProfile(dto, expertId));
    }

    @Test
    void testCheckAccountStatusThrowsAccessDenied() {
        Expert expert = new Expert();
        expert.setActivityStatus(ActivityStatus.ACTIVE);
        assertThrows(AccessDeniedException.class, () -> expertService.checkAccountStatus(expert));
    }

    @Test
    void testShowMeanPointsThrowsIfNoJobDone() {
        Expert expert = new Expert();
        expert.setJobDoneCount(0);
        when(repository.findById(1L)).thenReturn(Optional.of(expert));
        assertThrows(AccessDeniedException.class, () -> expertService.showMeanPoints(1L));
    }

    @Test
    void testApproveExpertRegistration() {
        Expert expert = new Expert();
        expert.setAccountStatus(AccountStatus.WAITING_TO_APPROVE);
        when(repository.findById(1L)).thenReturn(Optional.of(expert));

        expertService.approveExpertRegistration(1L);
        assertEquals(AccountStatus.APPROVED, expert.getAccountStatus());
        verify(repository).save(expert);
    }

    @Test
    void testDecreasePoint() {
        Expert expert = new Expert();
        expert.setSumPoints(100);
        Offer offer = new Offer();
        offer.setExpert(expert);

        expertService.decreasePoint(offer, 10);

        assertEquals(90, expert.getSumPoints());
    }
}
