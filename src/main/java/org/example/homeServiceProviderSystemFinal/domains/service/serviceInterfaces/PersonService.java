package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.dto.SearchFiltersRequestDTO;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public interface PersonService {

    void savePerson(Person person);

    Optional<Person> findByEmail (String email);

    List<Person> findAll(Specification<Person> specification);

    Person findById(Long personId);

    @Transactional(readOnly = true)
    List<Person> searchPerson(SearchFiltersRequestDTO filters);
}
