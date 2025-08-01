package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;


import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.BaseUserService.BaseUserService;
import org.example.homeServiceProviderSystemFinal.dto.ExpertCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ExpertUpdateProfileDTO;
import org.example.homeServiceProviderSystemFinal.dto.UserResponseDTO;

public interface ExpertService extends BaseUserService<Expert, ExpertCreationDTO> {

    void save(Expert expert);

    UserResponseDTO updateProfile(ExpertUpdateProfileDTO expertUpdateProfileDTO, Long expertId);

    void checkAccountStatus(Expert found);

    Expert findExpertById(Long id);

    Double showMeanPoints(Long expertId);

    void decreasePoint(Offer offer, Integer delayedPoints);

    void approveExpertRegistration(Long id);
}
