package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.dto.MainServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ParentServiceResponseDTO;

import java.util.List;

public interface ParentServiceService {

    void save(ParentService parentService);

    ParentService findParentServiceById(Long id);

    void deleteParentServiceById(Long id);

    void createService(MainServiceCreationDTO mainServiceCreationDTO);

    void updateService(String name, Long id);

    List<ParentServiceResponseDTO> getAllParentServices();
}
