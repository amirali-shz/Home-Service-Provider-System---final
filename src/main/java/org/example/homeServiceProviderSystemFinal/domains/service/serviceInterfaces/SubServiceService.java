package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceUpdateDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface SubServiceService {

    SubService findSubServiceById(Long id);

    void save(SubService subService);

    @Transactional
    Page<SubServiceResponseDTO> findAllSubServicesDto(Pageable pageable);

    void createSubServiceAndAddToParent(SubServiceCreationDTO subServiceCreationDTO, Long parentServiceId);

    void updateSubService(SubServiceUpdateDTO subServiceUpdateDTO, Long id);

    SubServiceResponseDTO getSubServiceById(Long id);

    void deleteSubServiceById(Long id);

    @Transactional
    void addExpertToSubService(Long serviceId, Long expertId) //todo cut to subServiceService
    ;

    @Transactional
    void deleteExpertFromSubService(Long serviceId, Long ExpertId);
}
