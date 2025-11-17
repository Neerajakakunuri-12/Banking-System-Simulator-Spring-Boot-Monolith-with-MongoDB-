package com.bankingsystem.banking.system.monolith.dto;

import jakarta.validation.constraints.NotEmpty;

/**
 * This is a DTO (Data Transfer Object). It's a best practice.
 * Instead of passing the full Account model to the controller,
 * the user only sends us the data we *need* to create a new account.
 * We also add validation here.
 */
public class CreateAccountRequest {

    @NotEmpty(message = "Holder name cannot be empty")
    private String holderName;

    // Getter
    public String getHolderName() {
        return holderName;
    }

    // Setter
    public void setHolderName(String holderName) {
        this.holderName = holderName;
    }
}