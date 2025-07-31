package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Wallet;
import org.example.homeServiceProviderSystemFinal.domains.entity.users.Expert;
import org.example.homeServiceProviderSystemFinal.dto.TransactionCreationDTO;
import org.example.homeServiceProviderSystemFinal.dto.TransactionResponseDTO;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

public interface WalletService {
    void save(Wallet wallet);

    @Transactional
    void payment(TransactionCreationDTO dto, Long customerId, Long offerId);

    @Transactional
    void chargeWallet(TransactionCreationDTO dto, Long customerId);

    Double showWalletBalance(Long expertId);

    Set<TransactionResponseDTO> showWalletHistory(Long expertId);

    void depositOfferedPriceToExpertWallet(Expert expert, Double price);
}
