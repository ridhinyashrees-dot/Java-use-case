package com.silo.service;

import com.silo.entity.Budget;
import com.silo.entity.Transaction;
import com.silo.repository.BudgetRepository;
import com.silo.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;

    public ReportService(TransactionRepository transactionRepository,
                         BudgetRepository budgetRepository) {

        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
    }

    public Map<String, Object> getDashboardSummary() {

        List<Transaction> transactions =
                transactionRepository.findAll();

        double revenue = 0;
        double expenses = 0;

        for (Transaction transaction : transactions) {

            if (transaction.getAmount() == null) {
                continue;
            }

            String type = transaction.getType();

            if ("SALE".equalsIgnoreCase(type)
                    || "CUSTOMER_PAYMENT".equalsIgnoreCase(type)) {

                revenue += transaction.getAmount();

            } else if ("PURCHASE".equalsIgnoreCase(type)
                    || "VENDOR_BILL".equalsIgnoreCase(type)
                    || "VENDOR_PAYMENT".equalsIgnoreCase(type)) {

                expenses += transaction.getAmount();
            }
        }

        double netResult = revenue - expenses;

        Map<String, Object> result = new HashMap<>();

        result.put("totalTransactions", transactions.size());
        result.put("totalRevenue", revenue);
        result.put("totalExpenses", expenses);
        result.put("netResult", netResult);

        return result;
    }

    public List<Budget> getBudgetReport() {
        return budgetRepository.findAll();
    }
}