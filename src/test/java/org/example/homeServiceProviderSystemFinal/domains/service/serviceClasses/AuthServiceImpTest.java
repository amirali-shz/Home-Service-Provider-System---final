package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import org.example.homeServiceProviderSystemFinal.dto.AuthRequestDTO;
import org.example.homeServiceProviderSystemFinal.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

public class AuthServiceImpTest {

    private JwtService jwtService;
    private AuthenticationManager authenticationManager;
    private AuthServiceImp authService;

    @BeforeEach
    void setUp() {
        jwtService = mock(JwtService.class);
        authenticationManager = mock(AuthenticationManager.class);
        authService = new AuthServiceImp(jwtService, authenticationManager);
    }

    @Test
    void testAuthLogin_ReturnsJwtToken() {
        String email = "test@example.com";
        String password = "password123";
        String expectedToken = "mocked-jwt-token";

        AuthRequestDTO authRequest = new AuthRequestDTO(email, password);

        UserDetails mockUserDetails = mock(UserDetails.class);
        when(mockUserDetails.getUsername()).thenReturn(email);

        Authentication mockAuthentication = mock(Authentication.class);
        when(mockAuthentication.getPrincipal()).thenReturn(mockUserDetails);

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(mockAuthentication);

        when(jwtService.generateToken(email)).thenReturn(expectedToken);

        String actualToken = authService.authLogin(authRequest);

        assertEquals(expectedToken, actualToken);
        verify(authenticationManager, times(1)).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtService, times(1)).generateToken(email);
    }
}
