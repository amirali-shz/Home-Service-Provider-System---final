package org.example.homeServiceProviderSystemFinal.repository;

import org.example.homeServiceProviderSystemFinal.domains.entity.payment.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {
}
