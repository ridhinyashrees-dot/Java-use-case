package com.silo.service;

import com.silo.entity.AccountingRecord;
import com.silo.entity.Budget;
import com.silo.exception.ResourceNotFoundException;
import com.silo.repository.AccountingRecordRepository;
import com.silo.repository.BudgetRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FinanceService {

    private final AccountingRecordRepository accountingRecordRepository;
    private final BudgetRepository budgetRepository;

    public FinanceService(AccountingRecordRepository accountingRecordRepository,
                          BudgetRepository budgetRepository) {

        this.accountingRecordRepository = accountingRecordRepository;
        this.budgetRepository = budgetRepository;
    }

    // ---------------- ACCOUNTING ----------------

    public AccountingRecord addAccountingRecord(AccountingRecord record) {
        validateRecord(record);
        record.setId(null);
        return accountingRecordRepository.save(record);
    }

    public List<AccountingRecord> getAccountingRecords() {
        return accountingRecordRepository.findAll();
    }

    public AccountingRecord updateAccountingRecord(Long id, AccountingRecord record) {

        AccountingRecord existing = accountingRecordRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accounting record not found with ID: " + id));

        validateRecord(record);

        existing.setAccountType(record.getAccountType());
        existing.setDescription(record.getDescription());
        existing.setAmount(record.getAmount());
        existing.setTransactionType(record.getTransactionType());

        if (record.getDate() != null) {
            existing.setDate(record.getDate());
        }

        return accountingRecordRepository.save(existing);
    }

    public void deleteAccountingRecord(Long id) {

        if (!accountingRecordRepository.existsById(id)) {
            throw new ResourceNotFoundException("Accounting record not found with ID: " + id);
        }
        accountingRecordRepository.deleteById(id);
    }

    private void validateRecord(AccountingRecord record) {

        if (record.getAccountType() == null || record.getAccountType().isBlank()) {
            throw new IllegalArgumentException("Account type is required.");
        }
        if (record.getAmount() == null || record.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        String type = record.getTransactionType() == null
                ? "" : record.getTransactionType().trim().toUpperCase();

        if (!type.equals("CREDIT") && !type.equals("DEBIT")) {
            throw new IllegalArgumentException("Transaction type must be CREDIT or DEBIT.");
        }
        record.setTransactionType(type);
    }

    // ---------------- BUDGET ----------------

    public Budget addBudget(Budget budget) {
        validateBudget(budget);
        budget.setId(null);
        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgets() {
        return budgetRepository.findAll();
    }

    public Budget updateBudget(Long id, Budget budget) {

        Budget existing = budgetRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with ID: " + id));

        validateBudget(budget);

        existing.setFacilityName(budget.getFacilityName());
        existing.setPlannedAmount(budget.getPlannedAmount());
        existing.setActualAmount(budget.getActualAmount());
        existing.calculateVariance();

        return budgetRepository.save(existing);
    }

    public void deleteBudget(Long id) {

        if (!budgetRepository.existsById(id)) {
            throw new ResourceNotFoundException("Budget not found with ID: " + id);
        }
        budgetRepository.deleteById(id);
    }

    private void validateBudget(Budget budget) {

        if (budget.getFacilityName() == null || budget.getFacilityName().isBlank()) {
            throw new IllegalArgumentException("Facility name is required.");
        }
        if (budget.getPlannedAmount() == null || budget.getPlannedAmount() < 0) {
            throw new IllegalArgumentException("Planned amount is required.");
        }
        if (budget.getActualAmount() == null) {
            budget.setActualAmount(0.0);
        }
        if (budget.getActualAmount() < 0) {
            throw new IllegalArgumentException("Actual amount cannot be negative.");
        }
    }
}
