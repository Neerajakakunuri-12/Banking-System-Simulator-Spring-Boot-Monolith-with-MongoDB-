package com.bankingsystem.banking.system.monolith.service;

import com.bankingsystem.banking.system.monolith.dto.CreateAccountRequest;
import com.bankingsystem.banking.system.monolith.exception.AccountNotFoundException;
import com.bankingsystem.banking.system.monolith.exception.InvalidAmountException;
import com.bankingsystem.banking.system.monolith.model.Account;
import com.bankingsystem.banking.system.monolith.repository.AccountRepository;
import com.bankingsystem.banking.system.monolith.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * This is the Unit Test for our AccountService.
 * We use Mockito to simulate the database (Repositories).
 */
@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    // These create "fake" versions of our repositories.
    @Mock
    private AccountRepository mockAccountRepo;
    @Mock
    private TransactionRepository mockTransactionRepo;

    // This injects the "fake" repositories into our *real* AccountService.
    @InjectMocks
    private AccountService accountService;

    private Account testAccount;

    // This runs before each test
    @BeforeEach
    void setUp() {
        // Create a standard account object to use in our tests
        testAccount = new Account();
        testAccount.setAccountNumber("TEST1234");
        testAccount.setHolderName("Test User");
        testAccount.setBalance(500.0);
    }

    /**
     * Test for the "happy path" of creating an account.
     */
    @Test
    void testCreateNewAccount_Success() {
        // Arrange (Setup)
        CreateAccountRequest request = new CreateAccountRequest();
        request.setHolderName("Test User");

        // Tell Mockito: "When the accountRepo.save() method is called with *any*
        // Account object, return that same object."
        when(mockAccountRepo.save(any(Account.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Act (Execute the method we are testing)
        Account result = accountService.createNewAccount(request);

        // Assert (Check the results)
        assertNotNull(result); // The account should not be null
        assertEquals("Test User", result.getHolderName()); // Name should match
        assertNotNull(result.getAccountNumber()); // Account number should be generated
        assertEquals(0.0, result.getBalance()); // Initial balance should be 0

        // Verify that the save method was called exactly 1 time.
        verify(mockAccountRepo, times(1)).save(any(Account.class));
    }

    /**
     * Test for the "happy path" of making a deposit.
     */
    @Test
    void testDepositFunds_Success() {
        // Arrange
        String acctNum = "TEST1234";
        double depositAmount = 100.0;

        // Tell Mockito: "When findByAccountNumber is called with "TEST1234",
        // return our testAccount."
        when(mockAccountRepo.findByAccountNumber(acctNum)).thenReturn(Optional.of(testAccount));

        // Tell Mockito: "When save is called, just return the account."
        when(mockAccountRepo.save(any(Account.class))).thenReturn(testAccount);

        // Act
        Account result = accountService.depositFunds(acctNum, depositAmount);

        // Assert
        assertNotNull(result);
        assertEquals(600.0, result.getBalance()); // 500 (start) + 100 (deposit)

        // Verify the database was called to find and save.
        verify(mockAccountRepo, times(1)).findByAccountNumber(acctNum);
        verify(mockAccountRepo, times(1)).save(testAccount);
        // Verify a transaction was logged
        verify(mockTransactionRepo, times(1)).save(any());
    }

    /**
     * Test for a "failure path" of making a deposit.
     */
    @Test
    void testDepositFunds_InvalidAmount() {
        // Arrange
        String acctNum = "TEST1234";
        double depositAmount = -50.0; // Invalid amount

        // Act & Assert
        // We *expect* the method to throw an InvalidAmountException
        Exception exception = assertThrows(InvalidAmountException.class, () -> {
            accountService.depositFunds(acctNum, depositAmount);
        });

        // Check that the error message is correct
        assertEquals("Deposit amount must be greater than zero.", exception.getMessage());

        // Verify that the database was *never* called to save
        verify(mockAccountRepo, never()).save(any());
        verify(mockTransactionRepo, never()).save(any());
    }

    /**
     * Test for a "failure path" when an account is not found.
     */
    @Test
    void testGetAccountDetails_NotFound() {
        // Arrange
        String acctNum = "FAKE1234";

        // Tell Mockito to return an empty result when searching
        when(mockAccountRepo.findByAccountNumber(acctNum)).thenReturn(Optional.empty());

        // Act & Assert
        Exception exception = assertThrows(AccountNotFoundException.class, () -> {
            accountService.getAccountDetails(acctNum);
        });

        assertEquals("Account not found with number: FAKE1234", exception.getMessage());
    }
}
