package com.bankingsystem.banking.system.monolith.repository;

import com.bankingsystem.banking.system.monolith.model.Account;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * This interface handles all database operations for the Account document.
 * Spring Data MongoDB will create the methods for us.
 */
@Repository
public interface AccountRepository extends MongoRepository<Account, String> {

    /**
     * We need a way to find an account by its *custom* accountNumber,
     * not just its MongoDB _id. This is a custom "derived query".
     * * Using Optional<> is a best practice to avoid null pointer exceptions.
     */
    Optional<Account> findByAccountNumber(String accountNumber);
}