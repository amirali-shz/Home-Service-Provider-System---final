package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.UserDetailsServiceImp;
import org.example.homeServiceProviderSystemFinal.myExceptions.NotFoundException;
import org.example.homeServiceProviderSystemFinal.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class UserDetailsServiceImpTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private UserDetailsServiceImp userDetailsService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void loadUserByUsername_shouldReturnUserDetails_whenPersonExists() {
        // Arrange
        String email = "test@example.com";
        Person mockPerson = mock(Person.class);  // چون Person پیاده‌ساز UserDetails است، mock کافی است.

        when(personRepository.findByEmail(email)).thenReturn(Optional.of(mockPerson));

        // Act
        var result = userDetailsService.loadUserByUsername(email);

        // Assert
        verify(personRepository).findByEmail(email);
        assertThat(result).isEqualTo(mockPerson);
    }

    @Test
    void loadUserByUsername_shouldThrowException_whenPersonNotFound() {
        // Arrange
        String email = "notfound@example.com";
        when(personRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act & Assert
        assertThatThrownBy(() -> userDetailsService.loadUserByUsername(email))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Person not found with email: " + email);

        verify(personRepository).findByEmail(email);
    }
}
