package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.dto.TransactionRequestDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

public interface WalletService {
    void save(Wallet wallet);

    @Transactional
    void payment(TransactionRequestDTO dto, Long customerId, Long offerId);

    @Transactional
    void chargeWallet(TransactionRequestDTO dto, Long customerId);

    Double showWalletBalance(Long expertId);

    Set<TransactionResponseDTO> showWalletHistory(Long expertId);

    void depositOfferedPriceToExpertWallet(Expert expert, Double price);
}
