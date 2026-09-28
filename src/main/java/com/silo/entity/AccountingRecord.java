package com.silo.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "accounting_records")
public class AccountingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String accountType;

    private String description;

    private Double amount;

    private String transactionType;

    private LocalDateTime date;

    public AccountingRecord() {
    }

    public AccountingRecord(String accountType,
                            String description,
                            Double amount,
                            String transactionType,
                            LocalDateTime date) {

        this.accountType = accountType;
        this.description = description;
        this.amount = amount;
        this.transactionType = transactionType;
        this.date = date;
    }

    @PrePersist
    public void setDate() {

        if (date == null) {
            date = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}