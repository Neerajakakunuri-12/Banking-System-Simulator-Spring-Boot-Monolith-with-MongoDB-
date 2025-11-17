package com.bankingsystem.banking.system.monolith.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.util.Date;

// Marks this class as a MongoDB document in the "accounts" collection [cite: 27, 88]
@Document(collection = "accounts")
public class Account {

    @Id
    private String id; // This is the MongoDB auto-generated _id [cite: 30]
    private String accountNumber; // Our custom unique account number [cite: 30]
    private String holderName; //[cite: 30]
    private double balance; //[cite: 30]
    private String status; //[cite: 30]
    private Date createdAt; //[cite: 30]

    // Constructors
    public Account() {
        this.createdAt = new Date();
        this.status = "ACTIVE"; //[cite: 21, 38]
        this.balance = 0.0; //[cite: 20]
    }

    // Getters and Setters (You can generate these with Lombok or IDE)
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }
    public double getBalance() { return balance; }
    public void setBalance(double balance) { this.balance = balance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}