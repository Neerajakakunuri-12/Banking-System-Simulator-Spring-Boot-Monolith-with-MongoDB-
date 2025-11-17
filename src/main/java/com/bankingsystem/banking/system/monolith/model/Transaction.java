package com.bankingsystem.banking.system.monolith.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

// Marks this class as a document in the "transactions" collection [cite: 56, 88]
@Document(collection = "transactions")
public class Transaction {

    @Id
    private String id; // MongoDB _id
    private String transactionId; // Custom TXN-ID [cite: 59]
    private String type; // DEPOSIT, WITHDRAW, TRANSFER [cite: 50, 59]
    private double amount;//[cite: 51, 59]
    private Date timestamp; //[cite: 52, 59]
    private String status; // SUCCESS, FAILED [cite: 53, 59]
    private String sourceAccount; // [cite: 59]
    private String destinationAccount; // [cite: 59]

    // Constructors
    public Transaction() {
        this.timestamp = new Date();
    }

    // --- Getters and Setters ---
    // (Generate them here)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public Date getTimestamp() { return timestamp; }
    public void setTimestamp(Date timestamp) { this.timestamp = timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSourceAccount() { return sourceAccount; }
    public void setSourceAccount(String sourceAccount) { this.sourceAccount = sourceAccount; }
    public String getDestinationAccount() { return destinationAccount; }
    public void setDestinationAccount(String destinationAccount) { this.destinationAccount = destinationAccount; }
}