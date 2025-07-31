package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SubServiceService;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.SubServiceUpdateDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sub-services")
@RequiredArgsConstructor
public class SubServiceController {

    private final SubServiceService subServiceService;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/create")
    public ResponseEntity<Void> createSubService(@RequestParam Long parentId,
                                                 @RequestBody SubServiceCreationDTO dto) {
        subServiceService.createSubServiceAndAddToParent(dto, parentId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("permitAll()")
    @GetMapping
    public ResponseEntity<List<SubServiceResponseDTO>> getAllSubServices() {
        return ResponseEntity.ok(subServiceService.findAllSubServicesDto());
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/get-sub-service")
    public ResponseEntity<SubServiceResponseDTO> getSubService(@RequestParam Long subServiceId) {
        return ResponseEntity.ok(subServiceService.getSubServiceById(subServiceId));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/delete-sub-service")    public ResponseEntity<Void> deleteSubService(@RequestParam Long subServiceId) {
        subServiceService.deleteSubServiceById(subServiceId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/update")
    public ResponseEntity<Void> updateSubService(@RequestBody SubServiceUpdateDTO dto,
                                                 @RequestParam Long subServiceId) {
        subServiceService.updateSubService(dto, subServiceId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/add-expert")
    public ResponseEntity<Void> addExpertToSubService(@RequestParam Long subServiceId,
                                                      @AuthenticationPrincipal Person expert) {
        subServiceService.addExpertToSubService(subServiceId, expert.getId());
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/remove-expert")
    public ResponseEntity<Void> removeExpertFromSubService(@RequestParam Long subServiceId,
                                                           @AuthenticationPrincipal Person expert) {
        subServiceService.deleteExpertFromSubService(subServiceId, expert.getId());
        return ResponseEntity.ok().build();
    }
}
