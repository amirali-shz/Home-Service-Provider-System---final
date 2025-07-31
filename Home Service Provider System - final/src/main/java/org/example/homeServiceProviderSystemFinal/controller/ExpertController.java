package org.example.homeServiceProviderSystemFinal.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.ExpertService;
import org.example.homeServiceProviderSystemFinal.dto.ExpertCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.ExpertUpdateProfileDTO;
import org.example.homeServiceProviderSystemFinal.dto.UserResponseDTO;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("api/expert")
@RequiredArgsConstructor
public class ExpertController {

    private final ExpertService expertService;
    private final Mapper mapper;

    @PostMapping("/register")
    public ResponseEntity<String> register(@RequestBody @Valid ExpertCreationDTO dto) {
        expertService.register(dto);
        return ResponseEntity.ok("Expert registered successfully. Awaiting approval.");
    }


    @PreAuthorize("hasRole('EXPERT')")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> findById(@PathVariable Long id) {
        Expert expert = expertService.findExpertById(id);
        return ResponseEntity.ok(mapper.expertEntityToResponseDto(expert));
    }

    @PreAuthorize("hasRole('EXPERT')")
    @PutMapping("/update")
    public ResponseEntity<UserResponseDTO> updateProfile(@AuthenticationPrincipal Person expert,
                                                @RequestBody @Valid ExpertUpdateProfileDTO dto) {
        UserResponseDTO userResponseDTO = expertService.updateProfile(dto, expert.getId());
        return ResponseEntity.ok(userResponseDTO);
    }

    @PreAuthorize("hasRole('EXPERT')")
    @GetMapping("/{id}/score")
    public ResponseEntity<Double> getExpertScore(@AuthenticationPrincipal Person expert) {
        Double score = expertService.showMeanPoints(expert.getId());
        return ResponseEntity.ok(score);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @PatchMapping("/{id}/approve")
    public ResponseEntity<String> approveExpert(@PathVariable Long id) {
        expertService.approveExpertRegistration(id);
        return ResponseEntity.ok("Expert approved successfully.");
    }

}
