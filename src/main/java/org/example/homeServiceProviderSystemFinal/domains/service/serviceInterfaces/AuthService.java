package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.dto.AuthRequestDTO;

public interface AuthService {
    String authLogin(AuthRequestDTO request);
}
