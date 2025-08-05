package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.WalletServiceImp;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.*;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.LackOfCreditException;
import org.example.homeServiceProviderSystemFinal.repository.WalletRepository;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

class WalletServiceImpTest {

    @Mock
    WalletRepository walletRepository;
    @Mock
    CustomerService customerService;
    @Mock
    TransactionService transactionService;
    @Mock
    ExpertService expertService;
    @Mock
    OfferService offerService;
    @Mock
    PersonService personService;

    @InjectMocks
    WalletServiceImp walletService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void payment_shouldDeductWalletBalanceAndSave_whenSufficientBalance() {
        // Arrange
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(100.0);

        Customer customer = new Customer();
        Wallet wallet = new Wallet();
        wallet.setBalance(200.0);
        wallet.setTransactions(new HashSet<>());
        customer.setWallet(wallet);

        Expert expert = new Expert();
        Wallet expertWallet = new Wallet();
        expertWallet.setBalance(50.0);
        expert.setWallet(expertWallet);

        Offer offer = new Offer();
        offer.setOfferedPrice(100.0);
        offer.setExpert(expert);
        offer.setOfferedStatus(null);

        Transaction transaction = new Transaction();
        transaction.setAmount(100.0);

        when(customerService.findCustomerById(anyLong())).thenReturn(customer);
        when(offerService.findOfferById(anyLong())).thenReturn(offer);
        when(transactionService.createTransaction(dto)).thenReturn(transaction);

        // Act
        walletService.payment(dto, 1L, 1L);

        // Assert
        assertThat(wallet.getBalance()).isEqualTo(100.0);
        assertThat(expertWallet.getBalance()).isEqualTo(120.0); // 50 + 0.7*100
        assertThat(wallet.getTransactions()).contains(transaction);

        verify(customerService).saveCustomer(customer);
        verify(expertService).save(expert);
        verify(walletRepository).save(wallet);
    }

    @Test
    void payment_shouldThrowLackOfCreditException_whenInsufficientBalance() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(300.0);

        Customer customer = new Customer();
        Wallet wallet = new Wallet();
        wallet.setBalance(100.0);
        customer.setWallet(wallet);

        Offer offer = new Offer();
        offer.setOfferedPrice(300.0);

        when(customerService.findCustomerById(anyLong())).thenReturn(customer);
        when(offerService.findOfferById(anyLong())).thenReturn(offer);

        assertThatThrownBy(() -> walletService.payment(dto, 1L, 1L))
                .isInstanceOf(LackOfCreditException.class)
                .hasMessageContaining("not enough credit");

        verifyNoInteractions(transactionService, expertService);
    }

    @Test
    void chargeWallet_shouldIncreaseBalanceAndSaveTransaction() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(150.0);

        Customer customer = new Customer();
        Wallet wallet = new Wallet();
        wallet.setBalance(100.0);
        wallet.setTransactions(new HashSet<>());
        customer.setWallet(wallet);

        Transaction transaction = new Transaction();
        when(customerService.findCustomerById(anyLong())).thenReturn(customer);
        when(transactionService.createTransaction(dto)).thenReturn(transaction);

        walletService.chargeWallet(dto, 1L);

        assertThat(wallet.getBalance()).isEqualTo(250.0);
        assertThat(wallet.getTransactions()).contains(transaction);
        verify(transactionService).save(transaction);
        verify(walletRepository).save(wallet);
    }

    @Test
    void chargeWallet_shouldCreateWalletIfNull() {
        TransactionRequestDTO dto = new TransactionRequestDTO();
        dto.setAmount(100.0);

        Customer customer = new Customer();
        customer.setWallet(null);

        Transaction transaction = new Transaction();
        when(customerService.findCustomerById(anyLong())).thenReturn(customer);
        when(transactionService.createTransaction(dto)).thenReturn(transaction);

        walletService.chargeWallet(dto, 1L);

        Wallet wallet = customer.getWallet();
        assertThat(wallet).isNotNull();
        assertThat(wallet.getBalance()).isEqualTo(100.0);
        assertThat(wallet.getTransactions()).contains(transaction);
        verify(walletRepository).save(wallet);
    }

    @Test
    void showWalletBalance_shouldReturnBalance() {
        Person person = new Person();
        Wallet wallet = new Wallet();
        wallet.setBalance(500.0);
        person.setWallet(wallet);

        when(personService.findById(anyLong())).thenReturn(person);

        Double balance = walletService.showWalletBalance(1L);

        assertThat(balance).isEqualTo(500.0);
    }
//
//    @Test
//    void showWalletHistory_shouldReturnTransactionDTOs() {
//        Expert expert = new Expert();
//        Wallet wallet = new Wallet();
//        Transaction tx1 = new Transaction();
//        tx1.setAmount(100.0);
//        tx1.setType(null);
//        tx1.setTransactionTime(LocalDateTime.now());
//        Transaction tx2 = new Transaction();
//        tx2.setAmount(200.0);
//        tx2.setType(null);
//        tx2.setTransactionTime(LocalDateTime.now());
//        Set<Transaction> transactions = new HashSet<>();
//        transactions.add(tx1);
//        transactions.add(tx2);
//
//        wallet.setTransactions(transactions);
//        expert.setWallet(wallet);
//
//        when(expertService.findExpertById(anyLong())).thenReturn(expert);
//
//        Set<TransactionResponseDTO> result = walletService.showWalletHistory(1L);
//
//        assertThat(result).hasSize(2);
//    }

    @Test
    void depositOfferedPriceToExpertWallet_shouldAddBalanceAndSave() {
        Expert expert = new Expert();
        Wallet wallet = new Wallet();
        wallet.setBalance(50.0);
        expert.setWallet(wallet);

        walletService.depositOfferedPriceToExpertWallet(expert, 30.0);

        assertThat(wallet.getBalance()).isEqualTo(80.0);
        verify(walletRepository).save(wallet);
    }

}
