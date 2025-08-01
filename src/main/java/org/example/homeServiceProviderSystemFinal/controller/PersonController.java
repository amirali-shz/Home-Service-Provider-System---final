package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.dto.PersonResponseDTO;
import org.example.homeServiceProviderSystemFinal.dto.SearchFiltersRequestDTO;
import org.example.homeServiceProviderSystemFinal.util.Mapper;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/persons")
@RequiredArgsConstructor
public class PersonController {

    private final PersonService personService;
    private final Mapper mapper;

    @PreAuthorize("hasRole('MANAGER')")
    @PostMapping("/search")
    public ResponseEntity<List<PersonResponseDTO>> searchPersons(@RequestBody SearchFiltersRequestDTO filters) {
        List<Person> persons = personService.searchPerson(filters);
        List<PersonResponseDTO> result = mapper.personToDtoList(persons);
        return ResponseEntity.ok(result);
    }
}