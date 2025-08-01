package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.email.EmailVerificationToken;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.EmailService;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.repository.EmailVerificationTokenRepository;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final EmailVerificationTokenRepository repository;
    private final JavaMailSender mailSender;
    private final PersonService personService;
    private final JavaMailSender emailSender;

    @Override
    public void saveToken(EmailVerificationToken verificationToken) {
        repository.save(verificationToken);
    }


    @Override
    public void sendSimpleMessage(
            String to, String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("ami.shzad@gmail.com");
        message.setTo(to);
        message.setSubject(subject);
        message.setText(text);
        emailSender.send(message);
    }

    @Override
    public void sendVerificationEmail(String toEmail, String token) {
        String subject = "Email Verification Link";
        String confirmationUrl = "http://localhost:8081/api/auth/verify?token=" + token;
        String message = "Please click on this link to activate your account:\n" + confirmationUrl;

        sendSimpleMessage(toEmail, subject, message);
    }

    @Override
    public void createAndSendVerificationMail(Person person) {
        String token = UUID.randomUUID().toString();
        EmailVerificationToken verificationToken = new EmailVerificationToken(
                token,
                LocalDateTime.now().plusMinutes(15),
                person
        );
        saveToken(verificationToken);

        sendVerificationEmail(person.getEmail(), token);
    }

    @Override
    public String verifyEmail(String token) {
        EmailVerificationToken verificationToken = repository.findEmailVerificationTokenByToken(token)
                .orElseThrow(() -> new IllegalStateException("Invalid verification token"));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            return "Token expired";
        }

        Person person = verificationToken.getUser();
        person.setEnabled(true);
        personService.savePerson(person);

        repository.delete(verificationToken);

        return "Account verified successfully";
    }

}
