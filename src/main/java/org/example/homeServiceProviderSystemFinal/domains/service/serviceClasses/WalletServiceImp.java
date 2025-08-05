package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.enumeration.TransactionType;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.serviceManagement.Offer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Customer;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Person;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.*;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.example.homeServiceProviderSystemFinal.myExceptions.LackOfCreditException;
import org.example.homeServiceProviderSystemFinal.repository.WalletRepository;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class WalletServiceImp implements WalletService {

    private final WalletRepository repository;
    private final CustomerService customerService;
    private final TransactionService transactionService;
    private final ExpertService expertService;
    private final OfferService offerService;
    private final PersonService personService;
    private final ValidatorUtil validatorUtil;


    @Override
    public void save(Wallet wallet) {
        repository.save(wallet);
    }


    @Override
    public void payment(TransactionRequestDTO dto, Long customerId, Long offerId) {
        validatorUtil.validate(dto);
        Customer foundCustomer = customerService.findCustomerById(customerId);
        Offer foundOffer = offerService.findOfferById(offerId);
        Wallet wallet = foundCustomer.getWallet();
        Double credit = wallet.getBalance();
        Double offeredPrice = foundOffer.getOfferedPrice();
        checkWalletBalance(offeredPrice, credit);
        wallet.setBalance(credit - offeredPrice);
        depositOfferedPriceToExpertWallet(foundOffer.getExpert(), 0.7 * offeredPrice);
        foundOffer.getExpert().setWallet(wallet);

        Transaction transaction = transactionService.createTransaction(dto);
        Set<Transaction> transactions = wallet.getTransactions();
        transactions.add(transaction);
        wallet.setTransactions(transactions);

        customerService.saveCustomer(foundCustomer);
        expertService.save(foundOffer.getExpert());
        save(wallet);
    }

    private void checkWalletBalance(Double offeredPrice, Double credit) {
        if (offeredPrice > credit) {
            throw new LackOfCreditException("not enough credit, please charge your wallet!");
        }
    }

    @Override
    public void chargeWallet(TransactionRequestDTO dto, Long customerId) {
        Customer customer = customerService.findCustomerById(customerId);
        checkTransactionAmount(dto);
        Wallet wallet = customer.getWallet();
        wallet = checkWalletNullPointer(wallet, customer);
        wallet.setBalance(wallet.getBalance() + dto.getAmount());
        wallet.setPerson(customer);
        Transaction transaction = transactionService.createTransaction(dto);
        transaction.setWallet(wallet);
        checkWalletTransactionNullPointer(wallet);
        wallet.getTransactions().add(transaction);
        transactionService.save(transaction);
        repository.save(wallet);
    }

    private void checkTransactionAmount(TransactionRequestDTO dto) {
        if (dto.getAmount() == null || dto.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private void checkWalletTransactionNullPointer(Wallet wallet) {
        if (wallet.getTransactions() == null) {
            wallet.setTransactions(new HashSet<>());
        }
    }

    private Wallet checkWalletNullPointer(Wallet wallet, Person person) {
        if (wallet == null) {
            wallet = new Wallet();
            wallet.setBalance(0.0);
            person.setWallet(wallet);
            wallet.setPerson(person);
        }
        return wallet;
    }

    @Override
    public Double showWalletBalance(Long personId) {
        Person foundPerson = personService.findById(personId);
        checkWalletNullPointer(foundPerson.getWallet(),  foundPerson);
        return foundPerson.getWallet().getBalance();
    }

    @Override
    public Page<TransactionResponseDTO> showWalletHistory(Long expertId, Pageable pageable) {
        Expert foundExpert = expertService.findExpertById(expertId);
        Wallet wallet = foundExpert.getWallet();

        Page<Transaction> transactionsPage = transactionService.findAllByWallet(wallet, pageable);

        return transactionsPage.map(tx -> new TransactionResponseDTO(
                tx.getAmount(),
                tx.getType(),
                tx.getTransactionTime()
        ));
    }

    @Override
    public void depositOfferedPriceToExpertWallet(Expert expert, Double price) {
        Wallet wallet = expert.getWallet();
        checkWalletNullPointer(wallet, expert);

        wallet.setBalance(wallet.getBalance() + price);

        Transaction tx = new Transaction();
        tx.setAmount(price);
        tx.setType(TransactionType.WALLET);
        tx.setTransactionTime(LocalDateTime.now());
        tx.setWallet(wallet);

        if (wallet.getTransactions() == null) {
            wallet.setTransactions(new HashSet<>());
        }
        wallet.getTransactions().add(tx);

        transactionService.save(tx);
        save(wallet);
    }

}
