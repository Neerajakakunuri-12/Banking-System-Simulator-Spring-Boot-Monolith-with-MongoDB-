package com.bankingsystem.banking.system.monolith.controller;


import com.bankingsystem.banking.system.monolith.dto.CreateAccountRequest;
import com.bankingsystem.banking.system.monolith.model.Account;
import com.bankingsystem.banking.system.monolith.model.Transaction;
import com.bankingsystem.banking.system.monolith.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * This is the REST Controller.
 * It defines all the API endpoints that an external client (like Postman
 * or a frontend application) can call.
 */
@RestController
@RequestMapping("/api/accounts") // Base URL for all endpoints in this class
public class AccountController {

    private final AccountService accountService;

    // We inject the service
    @Autowired
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * API to create a new account.
     * HTTP Method: POST
     * Endpoint: /api/accounts
     */
    @PostMapping
    public ResponseEntity<Account> createAccount(@Valid @RequestBody CreateAccountRequest request) {
        // The @Valid annotation triggers the validation we put in the DTO
        Account newAccount = accountService.createNewAccount(request);
        // Returns a 201 Created status
        return new ResponseEntity<>(newAccount, HttpStatus.CREATED);
    }

    /**
     * API to get account details.
     * HTTP Method: GET
     * Endpoint: /api/accounts/{accountNumber}
     */
    @GetMapping("/{accountNumber}")
    public ResponseEntity<Account> getAccount(@PathVariable String accountNumber) {
        Account account = accountService.getAccountDetails(accountNumber);
        return ResponseEntity.ok(account); // Returns a 200 OK
    }

    /**
     * API to deposit funds.
     * HTTP Method: PUT
     * Endpoint: /api/accounts/{accountNumber}/deposit
     */
    @PutMapping("/{accountNumber}/deposit")
    public ResponseEntity<Account> deposit(
            @PathVariable String accountNumber,
            @RequestBody Map<String, Double> request) {

        Double amount = request.get("amount");
        Account updatedAccount = accountService.depositFunds(accountNumber, amount);
        return ResponseEntity.ok(updatedAccount);
    }

    /**
     * API to withdraw funds.
     * HTTP Method: PUT
     * Endpoint: /api/accounts/{accountNumber}/withdraw
     */
    @PutMapping("/{accountNumber}/withdraw")
    public ResponseEntity<Account> withdraw(
            @PathVariable String accountNumber,
            @RequestBody Map<String, Double> request) {

        Double amount = request.get("amount");
        Account updatedAccount = accountService.withdrawFunds(accountNumber, amount);
        return ResponseEntity.ok(updatedAccount);
    }

    /**
     * API to transfer funds.
     * HTTP Method: POST
     * Endpoint: /api/accounts/transfer
     */
    @PostMapping("/transfer")
    public ResponseEntity<Transaction> transfer(
            @RequestBody Map<String, Object> request) {

        String fromAccount = (String) request.get("fromAccount");
        String toAccount = (String) request.get("toAccount");
        // We have to parse the amount carefully
        Double amount = Double.parseDouble(request.get("amount").toString());

        Transaction transaction = accountService.transferFunds(fromAccount, toAccount, amount);
        return ResponseEntity.ok(transaction);
    }

    /**
     * API to fetch all transactions for an account.
     * HTTP Method: GET
     * Endpoint: /api/accounts/{accountNumber}/transactions
     */
    @GetMapping("/{accountNumber}/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(@PathVariable String accountNumber) {
        List<Transaction> transactions = accountService.getAccountTransactions(accountNumber);
        return ResponseEntity.ok(transactions);
    }
}
