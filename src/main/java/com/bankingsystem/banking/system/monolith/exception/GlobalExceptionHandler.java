package com.bankingsystem.banking.system.monolith.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * This class acts as a global "catch-all" for our custom exceptions.
 * The @ControllerAdvice annotation tells Spring to use this class
 * to handle exceptions across the *entire* application.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * This method will run anytime an AccountNotFoundException is thrown
     * from anywhere in our code.
     * It returns a 404 Not Found status[cite: 185].
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleAccountNotFound(AccountNotFoundException ex) {
        // Here's a variation: we return a Map, not a custom object.
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Resource Not Found");
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
    }

    /**
     * This method will run for both balance and amount errors.
     * It returns a 400 Bad Request status[cite: 185].
     */
    @ExceptionHandler({InvalidAmountException.class, InsufficientBalanceException.class})
    public ResponseEntity<Map<String, String>> handleBadTransaction(RuntimeException ex) {
        Map<String, String> errorResponse = new HashMap<>();
        errorResponse.put("error", "Bad Request");
        errorResponse.put("message", ex.getMessage());
        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
    }
}