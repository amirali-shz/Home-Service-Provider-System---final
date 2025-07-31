package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.TransactionServiceImp;
import org.example.homeServiceProviderSystemFinal.dto.TransactionCreationDTO;
import org.example.homeServiceProviderSystemFinal.repository.TransactionRepository;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;

class TransactionServiceImpTest {

    @Mock
    private TransactionRepository repository;

    @Mock
    private ValidatorUtil validatorUtil;

    @InjectMocks
    private TransactionServiceImp service;

    @Captor
    private ArgumentCaptor<Transaction> transactionCaptor;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void save_shouldCallRepositorySave() {
        Transaction transaction = new Transaction();
        service.save(transaction);
        verify(repository).save(transaction);
    }

    @Test
    void createTransaction_shouldValidateAndSaveTransaction() {
        TransactionCreationDTO dto = new TransactionCreationDTO();
        dto.setAmount(1000.0);
        dto.setType(TransactionType.WALLET);
        dto.setCardNumber("1234-5678-9876-5432");

        Transaction result = service.createTransaction(dto);

        // اعتبارسنجی صدا زده شده باشد
        verify(validatorUtil).validate(dto);

        // ذخیره انجام شده باشد
        verify(repository).save(transactionCaptor.capture());
        Transaction savedTransaction = transactionCaptor.getValue();

        // داده‌ها درست تنظیم شده باشند
        assertThat(savedTransaction.getAmount()).isEqualTo(dto.getAmount());
        assertThat(savedTransaction.getType()).isEqualTo(dto.getType());
        assertThat(savedTransaction.getCreditCardNumber()).isEqualTo(dto.getCardNumber());

        // مقدار برگشتی نیز برابر ذخیره شده باشد
        assertThat(result).isEqualTo(savedTransaction);
    }

    @Test
    void createTransaction_shouldIgnoreNullCardNumber() {
        TransactionCreationDTO dto = new TransactionCreationDTO();
        dto.setAmount(2000.0);
        dto.setType(TransactionType.WALLET);
        dto.setCardNumber(null);

        Transaction result = service.createTransaction(dto);

        verify(validatorUtil).validate(dto);
        verify(repository).save(transactionCaptor.capture());

        Transaction saved = transactionCaptor.getValue();

        assertThat(saved.getCreditCardNumber()).isNull();
        assertThat(saved.getAmount()).isEqualTo(2000L);
        assertThat(saved.getType()).isEqualTo(TransactionType.WALLET);
        assertThat(result).isEqualTo(saved);
    }
}
