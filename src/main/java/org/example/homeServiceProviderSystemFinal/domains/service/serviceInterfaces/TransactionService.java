package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TransactionService {
    void save(Transaction transaction);

    Transaction createTransaction(TransactionRequestDTO dto);

    Page<Transaction> findAllByWallet(Wallet wallet, Pageable pageable);
}
