package com.bankingsystem.banking.system.monolith.repository;

import com.bankingsystem.banking.system.monolith.model.Transaction;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * This interface handles all database operations for the Transaction document.
 */
@Repository
public interface TransactionRepository extends MongoRepository<Transaction, String> {

    /**
     * This custom query will find all transactions where the given
     * account number was either the sender OR the receiver.
     * This is needed for the "Fetch transactions for an account" API.
     */
    List<Transaction> findBySourceAccountOrDestinationAccount(String sourceAccount, String destinationAccount);
}