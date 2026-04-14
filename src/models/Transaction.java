package models;

import java.time.LocalDateTime;

public class Transaction {
    private int transactionId;
    private int accountId;
    private TransactionType type;
    private double amount;

    private LocalDateTime transactionDate;

    public enum TransactionType {
        DEPOSIT, WITHDRAW, TRANSFER_SENT, TRANSFER_RECEIVED
    }

    // Getters and Setters
    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public TransactionType getType() { return type; }
    public void setType(TransactionType type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }


    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
}