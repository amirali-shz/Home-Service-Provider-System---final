package org.example.homeServiceProviderSystemFinal.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ManagerService;
import org.example.homeServiceProviderSystemFinal.dto.ManagerCreationDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/manager")
@RequiredArgsConstructor
public class ManagerController {

    private final ManagerService managerService;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid ManagerCreationDTO dto) {
        managerService.register(dto);
        return ResponseEntity.ok("Manager registered successfully.");
    }
}
