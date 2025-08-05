package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.dto.SearchFiltersRequestDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.PersonRepository;
import org.example.homeServiceProviderSystemFinal.repository.UserSpecification;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;


@Service
@RequiredArgsConstructor
@Transactional
public class PersonServiceImp implements PersonService {

    private final PersonRepository personRepository;

    @Override
    public void savePerson(Person person) {
        personRepository.save(person);
    }

    @Override
    public Optional<Person> findByEmail(String email) {
        return personRepository.findByEmail(email);
    }

    @Override
    public List<Person> findAll(Specification<Person> specification) {
        return personRepository.findAll(specification);
    }

    @Override
    public Person findById(Long personId) {
        return personRepository.findById(personId).orElseThrow(()-> new NotFoundException("Person not found"));
    }

    @Transactional(readOnly = true)
    @Override
    public List<Person> searchPerson(SearchFiltersRequestDTO filters) {
        Specification<Person> specification = null;

        specification = combine(specification, filters.role(), UserSpecification::hasRole);
        specification = combine(specification, filters.name(), UserSpecification::nameContains, this::isNotBlank);
        specification = combine(specification, filters.serviceName(), UserSpecification::hasService, this::isNotBlank);
        specification = combine(specification, filters.minRate(), UserSpecification::minRate);
        specification = combine(specification, filters.maxRate(), UserSpecification::maxRate);

        return findAll(specification);
    }


    private <T> Specification<Person> combine(Specification<Person> current,
                                              T value,
                                              Function<T, Specification<Person>> newSpec) {
        return value == null ? current : current == null ? newSpec.apply(value) : current.and(newSpec.apply(value));
    }

    private <T> Specification<Person> combine(Specification<Person> current,
                                              T value,
                                              Function<T, Specification<Person>> newSpec,
                                              Predicate<T> condition) {
        if (value == null || !condition.test(value)) {
            return current;
        }
        return current == null ? newSpec.apply(value) : current.and(newSpec.apply(value));
    }

    private boolean isNotBlank(String s) {
        return s != null && !s.isBlank();
    }


}
