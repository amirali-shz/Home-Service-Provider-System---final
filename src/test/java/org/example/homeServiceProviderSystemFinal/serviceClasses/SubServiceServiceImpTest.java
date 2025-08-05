package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.SubService;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.SubServiceServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ParentServiceService;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceUpdateDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.SubServiceRepository;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class SubServiceServiceImpTest {

    SubServiceRepository repository;
    ParentServiceService parentServiceService;
    ExpertService expertService;
    ValidatorUtil validatorUtil;
    Mapper mapper;

    SubServiceServiceImp service;

    @BeforeEach
    void setup() {
        repository = mock(SubServiceRepository.class);
        parentServiceService = mock(ParentServiceService.class);
        expertService = mock(ExpertService.class);
        validatorUtil = mock(ValidatorUtil.class);
        mapper = mock(Mapper.class);

        service = new SubServiceServiceImp(repository, parentServiceService, expertService, validatorUtil, mapper);
    }

    @Test
    void findSubServiceById_shouldReturnSubService_whenFound() {
        SubService subService = new SubService();
        when(repository.findById(1L)).thenReturn(Optional.of(subService));

        SubService result = service.findSubServiceById(1L);

        assertThat(result).isSameAs(subService);
    }

    @Test
    void findSubServiceById_shouldThrowNotFoundException_whenNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findSubServiceById(1L))
                .isInstanceOf(NotFoundException.class)
                .hasMessage("SubService not found");
    }

    @Test
    void createSubServiceAndAddToParent_shouldValidateAndSave() {
        SubServiceCreationDTO dto = mock(SubServiceCreationDTO.class);
        SubService subService = new SubService();
        ParentService parentService = new ParentService();

        when(mapper.createSubServiceDtoToEntity(dto)).thenReturn(subService);
        when(parentServiceService.findParentServiceById(10L)).thenReturn(parentService);

        service.createSubServiceAndAddToParent(dto, 10L);

        verify(validatorUtil).validate(dto);
        assertThat(subService.getParentService()).isSameAs(parentService);
        verify(repository).save(subService);
    }

    @Test
    void updateSubService_shouldUpdateFieldsAndSave() {
        SubServiceUpdateDTO dto = new SubServiceUpdateDTO("NewName", "NewDesc", 123.45);
        SubService subService = spy(new SubService());

        when(repository.findById(1L)).thenReturn(Optional.of(subService));

        service.updateSubService(dto, 1L);

        verify(subService).setName("NewName");
        verify(subService).setDescription("NewDesc");
        verify(subService).setBasePrice(123.45);
        verify(repository).save(subService);
    }

//    @Test
//    void findAllSubServicesDto_shouldReturnDtoList() {
//        ParentService parent = new ParentService();
//        parent.setId(1L);
//        parent.setName("ParentName");
//
//        SubService subService = new SubService();
//        subService.setId(5L);
//        subService.setName("SubName");
//        subService.setDescription("Desc");
//        subService.setBasePrice(99.99);
//        subService.setParentService(parent);
//
//        when(repository.findAll()).thenReturn(List.of(subService));
//
//        Pageable pageable = null;
//
//        Page<SubServiceResponseDTO> dtos = service.findAllSubServicesDto(pageable);
//
//        assertThat(dtos).hasSize(1);
//        SubServiceResponseDTO dto = dtos.get();
//
//        assertThat(dto.id()).isEqualTo(5L);
//        assertThat(dto.name()).isEqualTo("SubName");
//        assertThat(dto.description()).isEqualTo("Desc");
//        assertThat(dto.basePrice()).isEqualTo(99.99);
//        assertThat(dto.parentServiceId()).isEqualTo(1L);
//        assertThat(dto.parentServiceName()).isEqualTo("ParentName");
//    }

    @Test
    void addExpertToSubService_shouldAddExpertAndSave() {
        SubService subService = new SubService();
        subService.setExperts(new HashSet<>());

        Expert expert = new Expert();

        when(repository.findById(1L)).thenReturn(Optional.of(subService));
        when(expertService.findExpertById(2L)).thenReturn(expert);

        service.addExpertToSubService(1L, 2L);

        assertThat(subService.getExperts()).contains(expert);
        verify(repository).save(subService);
    }

    @Test
    void deleteExpertFromSubService_shouldRemoveExpertAndSave() {
        Expert expert = new Expert();
        Set<Expert> experts = new HashSet<>();
        experts.add(expert);

        SubService subService = new SubService();
        subService.setExperts(experts);

        when(repository.findById(1L)).thenReturn(Optional.of(subService));
        when(expertService.findExpertById(2L)).thenReturn(expert);

        service.deleteExpertFromSubService(1L, 2L);

        assertThat(subService.getExperts()).doesNotContain(expert);
        verify(repository).save(subService);
    }
}
