package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.ParentService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ParentServiceService;
import org.example.homeServiceProviderSystemFinal.dto.MainServiceCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ParentServiceResponseDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/parent-services")
@RequiredArgsConstructor
public class ParentServiceController {

    private final ParentServiceService parentServiceService;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/create")
    public ResponseEntity<Void> createParentService(@RequestBody MainServiceCreationDTO dto) {
        parentServiceService.createService(dto);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping
    public ResponseEntity<List<ParentServiceResponseDTO>> getAllParentServices() {
        List<ParentServiceResponseDTO> allParentServices = parentServiceService.getAllParentServices();
        return ResponseEntity.ok(allParentServices);
    }

    @PreAuthorize("permitAll()")
    @GetMapping("/{parentServiceId}")
    public ResponseEntity<ParentService> getParentServiceById(@PathVariable Long parentServiceId) {
        ParentService parentService = parentServiceService.findParentServiceById(parentServiceId);
        return ResponseEntity.ok(parentService);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @DeleteMapping("/{parentServiceId}")
    public ResponseEntity<Void> deleteParentServiceById(@PathVariable Long parentServiceId) {
        parentServiceService.deleteParentServiceById(parentServiceId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PutMapping("/update")
    public ResponseEntity<Void> updateParentService(@RequestParam Long parentServiceId, @RequestParam String name) {
        parentServiceService.updateService(name, parentServiceId);
        return ResponseEntity.ok().build();
    }
}
