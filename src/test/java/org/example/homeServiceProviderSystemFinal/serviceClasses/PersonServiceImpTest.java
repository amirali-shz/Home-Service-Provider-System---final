package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.PersonServiceImp;
import org.example.homeServiceProviderSystemFinal.dto.SearchFiltersRequestDTO;
import org.example.homeServiceProviderSystemFinal.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class PersonServiceImpTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonServiceImp personService;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void findByEmail_shouldReturnOptionalPerson_whenFound() {
        Person person = new Person();
        person.setEmail("test@example.com");

        when(personRepository.findByEmail("test@example.com")).thenReturn(Optional.of(person));

        Optional<Person> result = personService.findByEmail("test@example.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("test@example.com");
        verify(personRepository).findByEmail("test@example.com");
    }

    @Test
    void findByEmail_shouldReturnEmptyOptional_whenNotFound() {
        when(personRepository.findByEmail("notfound@example.com")).thenReturn(Optional.empty());

        Optional<Person> result = personService.findByEmail("notfound@example.com");

        assertThat(result).isEmpty();
        verify(personRepository).findByEmail("notfound@example.com");
    }

    @Test
    void findAll_shouldCallRepositoryFindAllWithSpecification() {
        @SuppressWarnings("unchecked")
        Specification<Person> spec = (Specification<Person>) mock(Specification.class);

        List<Person> expectedList = List.of(new Person(), new Person());

        when(personRepository.findAll(spec)).thenReturn(expectedList);

        List<Person> result = personService.findAll(spec);

        assertThat(result).hasSize(2);
        verify(personRepository).findAll(spec);
    }


    @Test
    void searchPerson_shouldBuildSpecificationAndCallFindAll() {
        // Arrange
        SearchFiltersRequestDTO filters = new SearchFiltersRequestDTO(
                "ROLE_ADMIN",
                "John",
                "Cleaning",
                3.0,
                5.0
        );

        when(personRepository.findAll(any(Specification.class))).thenReturn(List.of());

        // Act
        List<Person> result = personService.searchPerson(filters);

        // Assert
        assertThat(result).isEmpty();
        verify(personRepository).findAll(any(Specification.class));
    }


}
