package com.bankingsystem.banking.system.monolith.service;


import com.bankingsystem.banking.system.monolith.dto.CreateAccountRequest;
import com.bankingsystem.banking.system.monolith.exception.AccountNotFoundException;
import com.bankingsystem.banking.system.monolith.exception.InsufficientBalanceException;
import com.bankingsystem.banking.system.monolith.exception.InvalidAmountException;
import com.bankingsystem.banking.system.monolith.model.Account;
import com.bankingsystem.banking.system.monolith.model.Transaction;
import com.bankingsystem.banking.system.monolith.repository.AccountRepository;
import com.bankingsystem.banking.system.monolith.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional; // Import this!

import java.util.List;
import java.util.Random;

/**
 * This service class holds all the business logic for managing accounts
 * and performing transactions.
 */
@Service
public class AccountService {

    private final AccountRepository accountRepo;
    private final TransactionRepository transactionRepo;
    private final Random random = new Random();

    // Use constructor injection - this is a best practice
    @Autowired
    public AccountService(AccountRepository accountRepo, TransactionRepository transactionRepo) {
        this.accountRepo = accountRepo;
        this.transactionRepo = transactionRepo;
    }

    /**
     * Creates a new account.
     */
    public Account createNewAccount(CreateAccountRequest request) {
        Account newAccount = new Account();
        newAccount.setHolderName(request.getHolderName());
        newAccount.setAccountNumber(generateUniqueAccountNumber(request.getHolderName()));
        // Balance, status, and createdAt are set in the constructor

        // Save the new account to the database
        return accountRepo.save(newAccount);
    }

    /**
     * Finds an account by its public account number.
     */
    public Account getAccountDetails(String accountNumber) {
        // We use our custom repository method.
        // If not found, it throws the exception which our GlobalHandler will catch.
        return accountRepo.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new AccountNotFoundException("Account not found with number: " + accountNumber));
    }

    /**
     * Handles the logic for depositing funds.
     * @Transactional makes this an "all or nothing" operation.
     */
    @Transactional
    public Account depositFunds(String accountNumber, double amount) {
        validateAmount(amount, "Deposit");

        // Find the account or throw an error
        Account targetAccount = getAccountDetails(accountNumber);

        // Update the balance
        targetAccount.setBalance(targetAccount.getBalance() + amount);

        // Log the transaction
        logTransaction(
                "DEPOSIT",
                amount,
                "SUCCESS",
                null, // No source account for deposit
                accountNumber
        );

        // Save the updated account
        return accountRepo.save(targetAccount);
    }

    /**
     * Handles the logic for withdrawing funds.
     * @Transactional
     */
    @Transactional
    public Account withdrawFunds(String accountNumber, double amount) {
        validateAmount(amount, "Withdrawal");

        Account targetAccount = getAccountDetails(accountNumber);

        // Check for sufficient funds
        if (targetAccount.getBalance() < amount) {
            // Log a FAILED transaction
            logTransaction("WITHDRAW", amount, "FAILED", accountNumber, null);
            throw new InsufficientBalanceException("Not enough funds. Current balance: " + targetAccount.getBalance());
        }

        // Update balance
        targetAccount.setBalance(targetAccount.getBalance() - amount);

        // Log SUCCESS
        logTransaction("WITHDRAW", amount, "SUCCESS", accountNumber, null);

        // Save updated account
        return accountRepo.save(targetAccount);
    }

    /**
     * Handles the logic for transferring funds between two accounts.
     * This is the most complex operation.
     * @Transactional ensures that if the deposit fails, the withdrawal is rolled back.
     */
    @Transactional
    public Transaction transferFunds(String fromAccountNum, String toAccountNum, double amount) {
        validateAmount(amount, "Transfer");

        // 1. Get the source account
        Account sourceAccount = getAccountDetails(fromAccountNum);

        // 2. Get the destination account
        Account destAccount = getAccountDetails(toAccountNum);

        // 3. Check for sufficient balance
        if (sourceAccount.getBalance() < amount) {
            // Log failed transaction
            Transaction failedTxn = logTransaction("TRANSFER", amount, "FAILED", fromAccountNum, toAccountNum);
            throw new InsufficientBalanceException("Transfer failed. Insufficient funds in source account.");
        }

        // 4. Perform the transfer (debit from source, credit to destination)
        sourceAccount.setBalance(sourceAccount.getBalance() - amount);
        destAccount.setBalance(destAccount.getBalance() + amount);

        // 5. Save both updated accounts
        accountRepo.save(sourceAccount);
        accountRepo.save(destAccount);

        // 6. Log a SUCCESSFUL transaction
        return logTransaction("TRANSFER", amount, "SUCCESS", fromAccountNum, toAccountNum);
    }

    /**
     * Gets all transactions for a specific account.
     */
    public List<Transaction> getAccountTransactions(String accountNumber) {
        // First, check if the account even exists.
        getAccountDetails(accountNumber); // This will throw 404 if not found

        // Use our custom repository query
        return transactionRepo.findBySourceAccountOrDestinationAccount(accountNumber, accountNumber);
    }


    // --- Private Helper Methods (These make your code unique) ---

    /**
     * Helper to validate amounts.
     */
    private void validateAmount(double amount, String type) {
        if (amount <= 0) {
            throw new InvalidAmountException(type + " amount must be greater than zero.");
        }
    }

    /**
     * Helper to generate a unique account number (from our old project).
     */
    private String generateUniqueAccountNumber(String name) {
        String initials = name.trim().length() > 2 ?
                name.substring(0, 2).toUpperCase() :
                (name.toUpperCase() + "X");

        String number = String.format("%04d", random.nextInt(10000));

        // We can add a check here to ensure it's truly unique
        String generatedId = initials + number;

        // Check if it already exists (unlikely, but good practice)
        if (accountRepo.findByAccountNumber(generatedId).isPresent()) {
            return generateUniqueAccountNumber(name); // Try again
        }
        return generatedId;
    }

    /**
     * Helper to log all transactions in the database.
     */
    private Transaction logTransaction(String type, double amount, String status, String from, String to) {
        Transaction newTxn = new Transaction();
        newTxn.setTransactionId("TXN-" + System.currentTimeMillis()); // Custom TXN ID
        newTxn.setType(type);
        newTxn.setAmount(amount);
        newTxn.setStatus(status);
        newTxn.setSourceAccount(from);
        newTxn.setDestinationAccount(to);
        // Timestamp is set in the constructor

        return transactionRepo.save(newTxn);
    }
}
