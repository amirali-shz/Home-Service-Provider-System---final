package org.example.homeServiceProviderSystemFinal.serviceClasses;


import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.ParentServiceServiceImp;
import org.example.homeServiceProviderSystemFinal.dto.MainServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ParentServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.ParentServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

public class ParentServiceServiceImpTest {

    @Mock
    private ParentServiceRepository repository;

    @InjectMocks
    private ParentServiceServiceImp service;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_shouldCallRepositorySave() {
        ParentService parentService = new ParentService();
        service.save(parentService);
        verify(repository).save(parentService);
    }

    @Test
    void findParentServiceById_shouldReturnService_whenFound() {
        ParentService parentService = new ParentService();
        parentService.setId(1L);

        when(repository.findById(1L)).thenReturn(Optional.of(parentService));

        ParentService result = service.findParentServiceById(1L);
        assertThat(result).isEqualTo(parentService);
    }

    @Test
    void findParentServiceById_shouldThrowNotFoundException_whenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findParentServiceById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Service not found");
    }

    @Test
    void getAllParentServices_shouldReturnDTOList() {
        ParentService service1 = new ParentService();
        service1.setId(1L);
        service1.setName("Service 1");

        ParentService service2 = new ParentService();
        service2.setId(2L);
        service2.setName("Service 2");

        when(repository.findAll()).thenReturn(List.of(service1, service2));

        List<ParentServiceResponseDTO> dtos = service.getAllParentServices();

        assertThat(dtos).hasSize(2);
        assertThat(dtos.get(0).id()).isEqualTo(1L);
        assertThat(dtos.get(0).name()).isEqualTo("Service 1");
        assertThat(dtos.get(1).id()).isEqualTo(2L);
        assertThat(dtos.get(1).name()).isEqualTo("Service 2");
    }

    @Test
    void deleteParentServiceById_shouldCallRepositoryDelete() {
        service.deleteParentServiceById(1L);
        verify(repository).deleteById(1L);
    }

    @Test
    void createService_shouldSaveNewParentService() {
        MainServiceCreationDTO dto = mock(MainServiceCreationDTO.class);
        when(dto.name()).thenReturn("New Service");

        service.createService(dto);

        ArgumentCaptor<ParentService> captor = ArgumentCaptor.forClass(ParentService.class);
        verify(repository).save(captor.capture());

        ParentService saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("New Service");
    }

    @Test
    void updateService_shouldUpdateNameAndSave() {
        ParentService existingService = new ParentService();
        existingService.setId(1L);
        existingService.setName("Old Name");

        when(repository.findById(1L)).thenReturn(Optional.of(existingService));

        service.updateService("Updated Name", 1L);

        assertThat(existingService.getName()).isEqualTo("Updated Name");
        verify(repository).save(existingService);
    }

    @Test
    void updateService_shouldThrowNotFoundException_whenServiceNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.updateService("Any Name", 1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Service not found");
    }
}
