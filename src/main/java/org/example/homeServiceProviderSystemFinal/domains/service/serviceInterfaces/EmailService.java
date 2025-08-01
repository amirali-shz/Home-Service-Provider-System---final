package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.email.EmailVerificationToken;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;

public interface EmailService {
    void saveToken (EmailVerificationToken verificationToken);

    void sendSimpleMessage(
            String to, String subject, String text);

    void sendVerificationEmail(String toEmail, String token);

    void createAndSendVerificationMail (Person person);

    String verifyEmail(String token);
}
