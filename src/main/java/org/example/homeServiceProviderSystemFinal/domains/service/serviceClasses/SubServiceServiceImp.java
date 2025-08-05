package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ParentServiceService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SubServiceService;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceUpdateDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.SubServiceRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.function.Consumer;

@Service
@RequiredArgsConstructor
@Transactional
public class SubServiceServiceImp implements SubServiceService {

    private final SubServiceRepository repository;
    private final ParentServiceService parentServiceService;
    private final ExpertService expertService;
    private final ValidatorUtil validatorUtil;
    private final Mapper mapper;

    //CRUD METHODS

    @Override
    public void save(SubService subService) {
        repository.save(subService);
    }

    @Override
    public SubService findSubServiceById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("SubService not found"));
    }

    @Override
    public SubServiceResponseDTO getSubServiceById(Long id) {
        SubService subService = repository.findById(id)
                .orElseThrow(() -> new NotFoundException("SubService not found"));
        return Mapper.SubServiceEntityToResponseDto(subService);
    }


    @Override
    public void deleteSubServiceById(Long id) {
        SubService found = findSubServiceById(id);
        repository.delete(found);
    }

    @Transactional
    @Override
    public Page<SubServiceResponseDTO> findAllSubServicesDto(Pageable pageable) {
        return repository.findAll(pageable)
                .map(sub -> new SubServiceResponseDTO(
                        sub.getId(),
                        sub.getName(),
                        sub.getDescription(),
                        sub.getBasePrice(),
                        sub.getParentService() != null ? sub.getParentService().getId() : null,
                        sub.getParentService() != null ? sub.getParentService().getName() : null
                ));
    }


    //SPECIFIC Methods

    @Transactional
    @Override
    public void createSubServiceAndAddToParent(SubServiceCreationDTO subServiceCreationDTO, Long parentServiceId) {
        validatorUtil.validate(subServiceCreationDTO);
        SubService subService = mapper.createSubServiceDtoToEntity(subServiceCreationDTO);
        ParentService foundParent = parentServiceService.findParentServiceById(parentServiceId);
        subService.setParentService(foundParent);
        repository.save(subService);
    }

    @Override
    public void updateSubService(SubServiceUpdateDTO subServiceUpdateDTO, Long subServiceId) {
        SubService found = findSubServiceById(subServiceId);
        updateFieldIfPresent(subServiceUpdateDTO.name(), found::setName);
        updateFieldIfPresent(subServiceUpdateDTO.description(), found::setDescription);
        updateFieldIfPresent(subServiceUpdateDTO.basePrice(), found::setBasePrice);
        repository.save(found);
    }

    private <T> void updateFieldIfPresent(T newValue, Consumer<T> setter) {
        if (newValue != null) {
            setter.accept(newValue);
        }
    }

    @Transactional
    @Override
    public void addExpertToSubService(Long serviceId, Long expertId) {
        SubService foundService = findSubServiceById(serviceId);

        Expert foundExpert = expertService.findExpertById(expertId);
        Set<Expert> experts = foundService.getExperts();
        experts.add(foundExpert);

        foundService.setExperts(experts);
        save(foundService);
    }

    @Transactional
    @Override
    public void deleteExpertFromSubService(Long serviceId, Long ExpertId) {
        SubService foundService = findSubServiceById(serviceId);
        Expert foundExpert = expertService.findExpertById(ExpertId);
        Set<Expert> experts = foundService.getExperts();
        experts.remove(foundExpert);

        foundService.setExperts(experts);
        save(foundService);
    }
}
