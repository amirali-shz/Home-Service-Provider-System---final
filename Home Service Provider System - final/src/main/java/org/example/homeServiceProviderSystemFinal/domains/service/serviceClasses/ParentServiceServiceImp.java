package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ParentServiceService;
import org.example.homeServiceProviderSystemFinal.dto.MainServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ParentServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.ParentServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ParentServiceServiceImp implements ParentServiceService {

    private final ParentServiceRepository repository;

    //CRUD METHODS

    @Override
    public void save(ParentService parentService) {
        repository.save(parentService);
    }

    @Override
    public ParentService findParentServiceById(Long id) {
        return repository.findById(id).orElseThrow(() -> new NotFoundException("Service not found"));
    }

    @Override
    public List<ParentServiceResponseDTO> getAllParentServices() {
        return repository.findAll()
                .stream()
                .map(service -> new ParentServiceResponseDTO(service.getId(), service.getName()))
                .toList();
    }


    @Override
    public void deleteParentServiceById(Long id) {
        repository.deleteById(id);
    }

    //SPECIFIC Methods

    @Override
    public void createService(MainServiceCreationDTO mainServiceCreationDTO) {
        ParentService parentService = new ParentService();
        parentService.setName(mainServiceCreationDTO.name());
        repository.save(parentService);
    }

    @Override
    public void updateService(String name, Long id) {
        ParentService found = findParentServiceById(id);
        found.setName(name);
        repository.save(found);
    }

}
