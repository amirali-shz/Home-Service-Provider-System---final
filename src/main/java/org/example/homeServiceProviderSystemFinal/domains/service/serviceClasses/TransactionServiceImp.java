package org.example.homeServiceProviderSystemFinal.domains.service.serviceClasses;

import lombok.RequiredArgsConstructor;
import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.example.homeServiceProviderSystemFinal.domains.service.serviceInterfaces.TransactionService;
import org.example.homeServiceProviderSystemFinal.dto.TransactionCreationDTO;
import org.example.homeServiceProviderSystemFinal.repository.TransactionRepository;
import org.example.homeServiceProviderSystemFinal.util.ValidatorUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class TransactionServiceImp
        implements TransactionService {

    private final TransactionRepository repository;
    private final ValidatorUtil validatorUtil;

    @Override
    public void save(Transaction transaction) {
        repository.save(transaction);
    }

    @Override
    public Transaction createTransaction(TransactionCreationDTO dto) {
        validatorUtil.validate(dto);
        Transaction transaction = new Transaction();
        transaction.setAmount(dto.getAmount());
        transaction.setType(dto.getType());
        if (dto.getCardNumber() != null) {
            transaction.setCreditCardNumber(dto.getCardNumber());
        }
        save(transaction);
        return transaction;
    }

}
