package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;


import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.AccountStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.ActivityStatus;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.Role;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.*;
import org.example.homeServiceProviderSystemFinal.dto.ExpertCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ExpertUpdateProfileDTO;
import org.example.homeServiceProviderSystemFinal.dto.UserResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.AccessDeniedException;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.myExceptions.RepetitionException;
import org.example.homeServiceProviderSystemFinal.repository.ExpertRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.function.Consumer;

@Service
@Transactional
@RequiredArgsConstructor
public class ExpertServiceImp
        implements ExpertService{

    private final Mapper mapper;
    private final ExpertRepository repository;
    private final EmailService emailService;
    private final PersonService personService;
    private final ValidatorUtil validatorUtil;
    private final PasswordEncoder passwordEncoder;

    //CRUD Methods

    @Override
    public void save(Expert expert) {
        repository.save(expert);
    }

    @Override
    public Expert findExpertById(Long id) {
        return repository.findById(id).orElseThrow(()-> new NotFoundException("expert not found!"));
    }

    @Override
    public void register(ExpertCreationDTO expertCreationDTO) {
        validatorUtil.validate(expertCreationDTO);

        if (repository.findByEmail(expertCreationDTO.email()).isPresent()) {
            throw new RepetitionException("email already exists!");
        }

        Expert expert = mapper.createExpertDtoToEntity(expertCreationDTO);
        expert.setActivityStatus(ActivityStatus.INACTIVE);
        expert.setPersonRole(Role.EXPERT);
        repository.save(expert);
        emailService.createAndSendVerificationMail(expert);
    }

    @Transactional
    @Override
    public UserResponseDTO updateProfile(ExpertUpdateProfileDTO dto, Long expertId) {
        Expert found = repository.findById(expertId)
                .orElseThrow(() -> new NotFoundException("Expert Not found"));
        checkAccountStatus(found);
        validatorUtil.validate(dto);

        String newEmail = dto.email();
        if (newEmail != null && !newEmail.equals(found.getEmail())) {
            if (personService.findByEmail(newEmail).isPresent()) {
                throw new RepetitionException("Email already exists");
            }
            found.setEmail(newEmail);
        }
        updateFieldIfPresent(passwordEncoder.encode(dto.password()), found::setPassword);
        updateFieldIfPresent(dto.image(), found::setImage);

        found.setAccountStatus(AccountStatus.WAITING_TO_APPROVE);
        return mapper.expertEntityToResponseDto(repository.save(found));
    }

    @Override
    public <T> void updateFieldIfPresent(T newValue, Consumer<T> setter) {
        if (newValue != null) {
            setter.accept(newValue);
        }
    }

    @Override
    public void checkAccountStatus(Expert expert) {
        ActivityStatus status = expert.getActivityStatus();
        if (status == null) {
            throw new ValidationException("ActivityStatus is not set for this expert.");
        }

        if (status.equals(ActivityStatus.ACTIVE) || status.equals(ActivityStatus.WAITING)) {
            throw new AccessDeniedException("You are not allowed to perform this action now." +
                    " Please check your activity status!");
        }
    }

    @Override
    public Double showMeanPoints(Long expertId) {
        if (findExpertById(expertId).getJobDoneCount() == 0) {
            throw new AccessDeniedException("You do not have any submitted job yet");
        }
        return repository.findExpertScoreById(expertId);
    }

    @Override
    public void decreasePoint(Offer offer, Integer delayedPoints) {
        offer.getExpert().setSumPoints(offer.getExpert().getSumPoints() - delayedPoints);
    }

    @Override
    public void approveExpertRegistration(Long id) {
        Expert found = findExpertById(id);
        found.setAccountStatus(AccountStatus.APPROVED);
        save(found);
    }

}


