package org.example.homeServiceProviderSystemFinal.controller;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.EmailService;
import org.example.homeServiceProviderSystemFinal.dto.AuthRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.AuthResponseDTO;
import org.example.homeServiceProviderSystemFinal.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final EmailService emailService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody AuthRequestDTO request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        UserDetails user = (UserDetails) authentication.getPrincipal();

        String jwtToken = jwtService.generateToken(user.getUsername());

        return ResponseEntity.ok(new AuthResponseDTO(jwtToken));
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verify(@RequestParam("token") String token) {
        String result = emailService.verifyEmail(token);

        if (result.equals("Token expired")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(result);
        }

        return ResponseEntity.ok(result);
    }

}