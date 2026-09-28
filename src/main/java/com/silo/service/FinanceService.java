package com.silo.service;

import com.silo.entity.AccountingRecord;
import com.silo.entity.Budget;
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

    public AccountingRecord addAccountingRecord(
            AccountingRecord record) {

        return accountingRecordRepository.save(record);
    }

    public List<AccountingRecord> getAccountingRecords() {

        return accountingRecordRepository.findAll();
    }

    public Budget addBudget(Budget budget) {

        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgets() {

        return budgetRepository.findAll();
    }
}