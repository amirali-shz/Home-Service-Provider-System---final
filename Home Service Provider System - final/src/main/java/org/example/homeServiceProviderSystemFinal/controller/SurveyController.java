package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.SurveyService;
import org.example.homeServiceProviderSystemFinal.dto.SurveyCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.SurveyResponseDTO;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/survey")
@RequiredArgsConstructor
public class SurveyController {

    private final SurveyService surveyService;
    private final Mapper mapper;

    @PreAuthorize("hasRole('CUSTOMER')")
    @PostMapping("/create")
    public ResponseEntity<SurveyResponseDTO> createSurvey(@RequestParam Long orderId,
                                                          @RequestBody SurveyCreationDTO surveyCreationDTO) {
        SurveyResponseDTO response = surveyService.createCustomerSurvey(surveyCreationDTO, orderId);
        return ResponseEntity.ok(response);
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping("/get-survey")
    public ResponseEntity<SurveyResponseDTO> getSurveyById(@RequestParam Long surveyId) {
        return ResponseEntity.ok(surveyService.getDTOById(surveyId));
    }

    @PreAuthorize("hasRole('MANAGER')")
    @GetMapping
    public ResponseEntity<List<SurveyResponseDTO>> getAllSurveys() {
        return ResponseEntity.ok(mapper.survayToDTOList(surveyService.findAll()));
    }
}

