package org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.dto.TransactionCreationDTO;

public interface TransactionService {
    void save(Transaction transaction);

    Transaction createTransaction (TransactionCreationDTO dto);
}
