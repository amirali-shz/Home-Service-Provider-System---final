package org.example.homeServiceProviderSystemFinal.serviceClasses;

import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses.WalletServiceImp;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.LackOfCreditException;
import org.example.homeServiceProviderSystemFinal.repository.WalletRepository;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.*;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.*;
import org.springframework.data.domain.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletServiceImpTest {

    @InjectMocks
    private WalletServiceImp walletService;

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private CustomerService customerService;

    @Mock
    private TransactionService transactionService;

    @Mock
    private ExpertService expertService;

    @Mock
    private OfferService offerService;

    @Mock
    private PersonService personService;

    @Mock
    private ValidatorUtil validatorUtil;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void payment_shouldDecreaseCustomerWalletAndDepositToExpert() {
        // Arrange
        Long customerId = 1L;
        Long offerId = 2L;

        TransactionRequestDTO dto = new TransactionRequestDTO(TransactionType.WALLET, 100.0, null);

        Customer customer = new Customer();
        Wallet customerWallet = new Wallet();
        customerWallet.setBalance(200.0);
        customerWallet.setTransactions(new HashSet<>());
        customer.setWallet(customerWallet);

        Expert expert = new Expert();
        Wallet expertWallet = new Wallet();
        expertWallet.setBalance(50.0);
        expertWallet.setTransactions(new HashSet<>());
        expert.setWallet(expertWallet);

        Offer offer = new Offer();
        offer.setOfferedPrice(100.0);
        offer.setExpert(expert);

        when(customerService.findCustomerById(customerId)).thenReturn(customer);
        when(offerService.findOfferById(offerId)).thenReturn(offer);
        when(transactionService.createTransaction(dto)).thenReturn(new Transaction());

        walletService.payment(dto, customerId, offerId);

        assertEquals(100.0, customerWallet.getBalance());
        assertEquals(120.0, expertWallet.getBalance());
        verify(transactionService).save(any(Transaction.class));
        verify(customerService).saveCustomer(customer);
        verify(expertService).save(expert);
        verify(walletRepository).save(customerWallet);
    }

    @Test
    void payment_shouldThrowIfNotEnoughBalance() {
        Long customerId = 1L;
        Long offerId = 2L;
        TransactionRequestDTO dto = new TransactionRequestDTO(TransactionType.WALLET, 300.0, null);

        Customer customer = new Customer();
        Wallet customerWallet = new Wallet();
        customerWallet.setBalance(100.0);
        customer.setWallet(customerWallet);

        Offer offer = new Offer();
        offer.setOfferedPrice(300.0);

        when(customerService.findCustomerById(customerId)).thenReturn(customer);
        when(offerService.findOfferById(offerId)).thenReturn(offer);

        assertThrows(LackOfCreditException.class, () -> walletService.payment(dto, customerId, offerId));
    }

    @Test
    void chargeWallet_shouldIncreaseBalanceAndSaveTransaction() {
        Long customerId = 1L;
        TransactionRequestDTO dto = new TransactionRequestDTO(TransactionType.WALLET, 50.0, null);

        Customer customer = new Customer();
        Wallet wallet = new Wallet();
        wallet.setBalance(100.0);
        wallet.setTransactions(new HashSet<>());
        customer.setWallet(wallet);

        when(customerService.findCustomerById(customerId)).thenReturn(customer);
        when(transactionService.createTransaction(dto)).thenReturn(new Transaction());

        walletService.chargeWallet(dto, customerId);

        assertEquals(150.0, wallet.getBalance());
        verify(transactionService).save(any(Transaction.class));
        verify(walletRepository).save(wallet);
    }

    @Test
    void chargeWallet_shouldCreateWalletIfNull() {
        Long customerId = 1L;
        TransactionRequestDTO dto = new TransactionRequestDTO(TransactionType.WALLET, 50.0, null);

        Customer customer = new Customer();
        customer.setWallet(null);

        when(customerService.findCustomerById(customerId)).thenReturn(customer);
        when(transactionService.createTransaction(dto)).thenReturn(new Transaction());

        walletService.chargeWallet(dto, customerId);

        Wallet wallet = customer.getWallet();
        assertNotNull(wallet);
        assertEquals(50.0, wallet.getBalance());
        verify(walletRepository).save(wallet);
    }

    @Test
    void showWalletBalance_shouldReturnBalance() {
        Person person = new Person();
        Wallet wallet = new Wallet();
        wallet.setBalance(120.0);
        person.setWallet(wallet);

        when(personService.findById(1L)).thenReturn(person);

        Double balance = walletService.showWalletBalance(1L);
        assertEquals(120.0, balance);
    }

    @Test
    void showWalletHistory_shouldReturnPageOfTransactionResponseDTO() {
        Expert expert = new Expert();
        Wallet wallet = new Wallet();
        expert.setWallet(wallet);

        Transaction tx1 = new Transaction();
        tx1.setAmount(100.0);
        tx1.setType(TransactionType.WALLET);
        tx1.setTransactionTime(LocalDateTime.now());

        Transaction tx2 = new Transaction();
        tx2.setAmount(200.0);
        tx2.setType(TransactionType.WALLET);
        tx2.setTransactionTime(LocalDateTime.now());

        List<Transaction> txList = List.of(tx1, tx2);
        Page<Transaction> transactionPage = new PageImpl<>(txList);

        when(expertService.findExpertById(anyLong())).thenReturn(expert);
        when(transactionService.findAllByWallet(wallet, PageRequest.of(0, 10))).thenReturn(transactionPage);

        Page<TransactionResponseDTO> result = walletService.showWalletHistory(1L, PageRequest.of(0, 10));
        assertEquals(2, result.getTotalElements());
        assertEquals(txList.get(0).getAmount(), result.getContent().get(0).getAmount());
    }

    @Test
    void depositOfferedPriceToExpertWallet_shouldIncreaseWalletAndSaveTransaction() {
        Expert expert = new Expert();
        Wallet wallet = new Wallet();
        wallet.setBalance(100.0);
        wallet.setTransactions(new HashSet<>());
        expert.setWallet(wallet);

        walletService.depositOfferedPriceToExpertWallet(expert, 50.0);

        assertEquals(150.0, wallet.getBalance());
        verify(transactionService).save(any(Transaction.class));
        verify(walletRepository).save(wallet);
    }

}
