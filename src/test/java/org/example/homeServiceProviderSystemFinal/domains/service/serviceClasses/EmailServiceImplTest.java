package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.email.EmailVerificationToken;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.PersonService;
import org.example.homeServiceProviderSystemFinal.repository.EmailVerificationTokenRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EmailServiceImplTest {

    private EmailVerificationTokenRepository repository;
    private JavaMailSender emailSender;
    private PersonService personService;
    private EmailServiceImpl emailService;

    @BeforeEach
    void setUp() {
        repository = mock(EmailVerificationTokenRepository.class);
        JavaMailSender mailSender = mock(JavaMailSender.class);
        emailSender = mock(JavaMailSender.class);
        personService = mock(PersonService.class);
        emailService = new EmailServiceImpl(repository, mailSender, personService, emailSender);
    }

    @Test
    void saveToken_shouldSaveToken() {
        EmailVerificationToken token = new EmailVerificationToken();
        emailService.saveToken(token);
        verify(repository).save(token);
    }

    @Test
    void sendSimpleMessage_shouldSendEmail() {
        emailService.sendSimpleMessage("to@example.com", "Test Subject", "Hello");

        ArgumentCaptor<SimpleMailMessage> messageCaptor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(messageCaptor.capture());

        SimpleMailMessage sentMessage = messageCaptor.getValue();
        assertNotNull(sentMessage.getTo());
        assertEquals("to@example.com", sentMessage.getTo()[0]);
        assertEquals("Test Subject", sentMessage.getSubject());
        assertEquals("Hello", sentMessage.getText());
        assertEquals("ami.shzad@gmail.com", sentMessage.getFrom());
    }

    @Test
    void sendVerificationEmail_shouldSendEmailWithTokenLink() {
        String email = "test@example.com";
        String token = "abc123";

        emailService.sendVerificationEmail(email, token);

        ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
        verify(emailSender).send(captor.capture());

        String expectedLink = "http://localhost:8081/api/auth/verify?token=abc123";
        String message = captor.getValue().getText();

        assertNotNull(message);
        assertTrue(message.contains(expectedLink));
    }
    @Test
    void createAndSendVerificationMail_shouldGenerateAndSendToken() {
        Person person = new Person();
        person.setEmail("ali@example.com");

        emailService.createAndSendVerificationMail(person);

        verify(repository).save(any(EmailVerificationToken.class));
        verify(emailSender).send(any(SimpleMailMessage.class));
    }
    @Test
    void verifyEmail_shouldEnableUserAndDeleteToken() {
        String token = UUID.randomUUID().toString();
        Person person = new Person();
        person.setEnabled(false);
        EmailVerificationToken verificationToken = new EmailVerificationToken(
                token,
                LocalDateTime.now().plusMinutes(15),
                person
        );

        when(repository.findEmailVerificationTokenByToken(token)).thenReturn(Optional.of(verificationToken));

        String result = emailService.verifyEmail(token);

        assertTrue(person.isEnabled());
        assertEquals("Account verified successfully", result);
        verify(personService).savePerson(person);
        verify(repository).delete(verificationToken);
    }

    @Test
    void verifyEmail_shouldReturnTokenExpiredIfPastExpiryDate() {
        String token = "expiredToken";
        EmailVerificationToken expiredToken = new EmailVerificationToken(
                token,
                LocalDateTime.now().minusMinutes(1),
                new Person()
        );

        when(repository.findEmailVerificationTokenByToken(token)).thenReturn(Optional.of(expiredToken));

        String result = emailService.verifyEmail(token);
        assertEquals("Token expired", result);
    }

    @Test
    void verifyEmail_shouldThrowIfTokenInvalid() {
        when(repository.findEmailVerificationTokenByToken("invalid")).thenReturn(Optional.empty());

        assertThrows(IllegalStateException.class, () -> emailService.verifyEmail("invalid"));
    }
}


