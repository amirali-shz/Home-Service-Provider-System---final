package org.example.homeServiceProviderSystemFinal.serviceClasses;

import jakarta.validation.ValidationException;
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
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.myExceptions.RepetitionException;
import org.example.homeServiceProviderSystemFinal.repository.ExpertRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ExpertServiceImpTest {

    @InjectMocks
    private ExpertServiceImp expertService;

    @Mock
    private ExpertRepository repository;
    @Mock
    private Mapper mapper;
    @Mock
    private ValidatorUtil validatorUtil;
    @Mock
    private EmailService emailService;
    @Mock
    private PersonService personService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    // findExpertById - وقتی کارشناس وجود دارد
    @Test
    void findExpertById_existingId_returnsExpert() {
        Expert expert = new Expert();
        expert.setId(1L);
        when(repository.findById(1L)).thenReturn(Optional.of(expert));

        Expert found = expertService.findExpertById(1L);

        assertNotNull(found);
        assertEquals(1L, found.getId());
    }

    // findExpertById - وقتی کارشناس وجود ندارد
    @Test
    void findExpertById_nonExistingId_throwsNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> expertService.findExpertById(1L));
    }

    // register - وقتی ثبت‌نام موفق است
    @Test
    void register_whenEmailNotExists_savesExpertAndSendsEmail() {
        ExpertCreationDTO dto = new ExpertCreationDTO("Ali", "Reza", "ali@mail.com", "password123", new byte[300000]);
        when(repository.findByEmail(dto.email())).thenReturn(Optional.empty());

        Expert expertEntity = new Expert();
        when(mapper.createExpertDtoToEntity(dto)).thenReturn(expertEntity);

        expertService.register(dto);

        verify(validatorUtil).validate(dto);
        verify(repository).save(expertEntity);
        verify(emailService).createAndSendVerificationMail(expertEntity);
    }

    // updateProfile - وقتی همه چیز درست است و ایمیل تغییر می‌کند
    @Test
    void updateProfile_whenEmailChangedAndNotDuplicate_updatesAndReturnsDto() {
        Long expertId = 1L;
        ExpertUpdateProfileDTO dto = new ExpertUpdateProfileDTO("new@mail.com", "pass1234", new byte[300000]);
        Expert expert = new Expert();
        expert.setEmail("old@mail.com");
        expert.setActivityStatus(ActivityStatus.INACTIVE);

        when(repository.findById(expertId)).thenReturn(Optional.of(expert));
        when(personService.findByEmail(dto.email())).thenReturn(Optional.empty());
        when(repository.save(expert)).thenReturn(expert);
        when(mapper.expertEntityToResponseDto(expert)).thenReturn(new UserResponseDTO());

        UserResponseDTO response = expertService.updateProfile(dto, expertId);

        assertNotNull(response);
        assertEquals(AccountStatus.WAITING_TO_APPROVE, expert.getAccountStatus());
        assertEquals("new@mail.com", expert.getEmail());

        verify(validatorUtil).validate(dto);
        verify(repository).save(expert);
    }

    // updateProfile - وقتی ایمیل جدید تکراری است
    @Test
    void updateProfile_whenEmailDuplicate_throwsRepetitionException() {
        Long expertId = 1L;
        ExpertUpdateProfileDTO dto = new ExpertUpdateProfileDTO("dup@mail.com", "pass1234", new byte[300000]);
        Expert expert = new Expert();
        expert.setEmail("old@mail.com");
        expert.setActivityStatus(ActivityStatus.INACTIVE);

        when(repository.findById(expertId)).thenReturn(Optional.of(expert));
        when(personService.findByEmail(dto.email())).thenReturn(Optional.of(new Expert()));

        assertThrows(RepetitionException.class, () -> expertService.updateProfile(dto, expertId));

        verify(validatorUtil).validate(dto);
    }

    // checkAccountStatus - وقتی status برابر null است
    @Test
    void checkAccountStatus_whenActivityStatusNull_throwsValidationException() {
        Expert expert = new Expert();
        expert.setActivityStatus(null);

        assertThrows(ValidationException.class, () -> expertService.checkAccountStatus(expert));
    }

    // checkAccountStatus - وقتی status برابر ACTIVE است
    @Test
    void checkAccountStatus_whenActiveStatus_throwsAccessDenied() {
        Expert expert = new Expert();
        expert.setActivityStatus(ActivityStatus.ACTIVE);

        assertThrows(AccessDeniedException.class, () -> expertService.checkAccountStatus(expert));
    }

    // showMeanPoints - وقتی هیچ کاری انجام نشده (jobDoneCount==0)
    @Test
    void showMeanPoints_whenJobDoneCountZero_throwsAccessDenied() {
        Expert expert = new Expert();
        expert.setId(1L);
        expert.setJobDoneCount(0);

        when(repository.findById(1L)).thenReturn(Optional.of(expert));

        assertThrows(AccessDeniedException.class, () -> expertService.showMeanPoints(1L));
    }

    // showMeanPoints - وقتی کارشناس دارای امتیاز است
    @Test
    void showMeanPoints_whenJobDoneCountGreaterThanZero_returnsScore() {
        Expert expert = new Expert();
        expert.setId(1L);
        expert.setJobDoneCount(5);

        when(repository.findById(1L)).thenReturn(Optional.of(expert));
        when(repository.findExpertScoreById(1L)).thenReturn(4.5);

        Double score = expertService.showMeanPoints(1L);

        assertEquals(4.5, score);
    }

    // decreasePoint - کاهش امتیاز
    @Test
    void decreasePoint_shouldDecreaseExpertSumPoints() {
        Expert expert = new Expert();
        expert.setSumPoints(10);

        Offer offer = new Offer();
        offer.setExpert(expert);

        expertService.decreasePoint(offer, 3);

        assertEquals(7, expert.getSumPoints());
    }

    // approveExpertRegistration - تغییر وضعیت به APPROVED
    @Test
    void approveExpertRegistration_shouldSetAccountStatusToApproved() {
        Expert expert = new Expert();
        expert.setAccountStatus(AccountStatus.WAITING_TO_APPROVE);
        when(repository.findById(1L)).thenReturn(Optional.of(expert));

        expertService.approveExpertRegistration(1L);

        assertEquals(AccountStatus.APPROVED, expert.getAccountStatus());
        verify(repository).save(expert);
    }
}
