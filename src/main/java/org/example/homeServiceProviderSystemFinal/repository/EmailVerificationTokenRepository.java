package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.email.EmailVerificationToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmailVerificationTokenRepository extends JpaRepository<EmailVerificationToken, Long> {

    Optional<EmailVerificationToken> findEmailVerificationTokenByToken(String token);

}
