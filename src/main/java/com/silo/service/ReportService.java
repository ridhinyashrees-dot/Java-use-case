package com.silo.service;

import com.silo.entity.AccountingRecord;
import com.silo.entity.Budget;
import com.silo.entity.SiloUnit;
import com.silo.entity.Telemetry;
import com.silo.entity.Transaction;
import com.silo.repository.AccountingRecordRepository;
import com.silo.repository.BudgetRepository;
import com.silo.repository.CustomerRepository;
import com.silo.repository.SiloUnitRepository;
import com.silo.repository.TransactionRepository;
import com.silo.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Service
public class ReportService {

    private final TransactionRepository transactionRepository;
    private final BudgetRepository budgetRepository;
    private final SiloUnitRepository siloUnitRepository;
    private final CustomerRepository customerRepository;
    private final VendorRepository vendorRepository;
    private final AccountingRecordRepository accountingRecordRepository;
    private final SiloService siloService;

    public ReportService(TransactionRepository transactionRepository,
                         BudgetRepository budgetRepository,
                         SiloUnitRepository siloUnitRepository,
                         CustomerRepository customerRepository,
                         VendorRepository vendorRepository,
                         AccountingRecordRepository accountingRecordRepository,
                         SiloService siloService) {

        this.transactionRepository = transactionRepository;
        this.budgetRepository = budgetRepository;
        this.siloUnitRepository = siloUnitRepository;
        this.customerRepository = customerRepository;
        this.vendorRepository = vendorRepository;
        this.accountingRecordRepository = accountingRecordRepository;
        this.siloService = siloService;
    }

    /**
     * One summary used by both the Dashboard and the Reports page.
     * Everything is calculated from the real database rows.
     */
    public Map<String, Object> getDashboardSummary() {

        List<Transaction> transactions = transactionRepository.findAll();

        double revenue = 0;
        double expenses = 0;
        double receivables = 0;
        double payables = 0;
        double cashIn = 0;
        double cashOut = 0;

        Map<String, double[]> byType = new TreeMap<>();
        Map<YearMonth, double[]> monthly = new TreeMap<>();

        YearMonth now = YearMonth.now();
        for (int i = 5; i >= 0; i--) {
            monthly.put(now.minusMonths(i), new double[2]);
        }

        for (Transaction t : transactions) {

            double amount = t.getAmount() == null ? 0 : t.getAmount();
            String type = t.getType() == null ? "" : t.getType().toUpperCase();
            boolean paid = "PAID".equalsIgnoreCase(t.getStatus());

            double[] typeTotals = byType.computeIfAbsent(type, k -> new double[2]);
            typeTotals[0] += 1;
            typeTotals[1] += amount;

            double[] month = t.getDate() == null ? null : monthly.get(YearMonth.from(t.getDate()));

            switch (type) {
                case "SALE" -> {
                    revenue += amount;
                    if (month != null) month[0] += amount;
                }
                case "PURCHASE" -> {
                    expenses += amount;
                    if (month != null) month[1] += amount;
                }
                case "CUSTOMER_INVOICE" -> {
                    if (!paid) receivables += amount;
                }
                case "VENDOR_BILL" -> {
                    if (!paid) payables += amount;
                }
                case "CUSTOMER_PAYMENT" -> cashIn += amount;
                case "VENDOR_PAYMENT" -> cashOut += amount;
                default -> { }
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();

        // original keys (kept for compatibility)
        result.put("totalTransactions", transactions.size());
        result.put("totalRevenue", revenue);
        result.put("totalExpenses", expenses);
        result.put("netResult", revenue - expenses);

        // finance
        result.put("receivables", receivables);
        result.put("payables", payables);
        result.put("cashIn", cashIn);
        result.put("cashOut", cashOut);

        // people
        result.put("customers", customerRepository.count());
        result.put("vendors", vendorRepository.count());

        // silos
        List<SiloUnit> silos = siloUnitRepository.findAll();
        double totalCapacity = 0;
        long activeSilos = 0;

        for (SiloUnit silo : silos) {
            if (silo.getCapacity() != null) totalCapacity += silo.getCapacity();
            if ("ACTIVE".equalsIgnoreCase(silo.getStatus())) activeSilos++;
        }

        long aerationAlerts = 0;
        for (Telemetry t : siloService.getLatestTelemetryPerSilo()) {
            if ("AERATION REQUIRED".equalsIgnoreCase(t.getStatus())) aerationAlerts++;
        }

        result.put("totalSilos", silos.size());
        result.put("activeSilos", activeSilos);
        result.put("totalCapacity", totalCapacity);
        result.put("aerationAlerts", aerationAlerts);

        // accounting totals
        double credits = 0;
        double debits = 0;
        for (AccountingRecord r : accountingRecordRepository.findAll()) {
            double amount = r.getAmount() == null ? 0 : r.getAmount();
            if ("CREDIT".equalsIgnoreCase(r.getTransactionType())) credits += amount;
            else if ("DEBIT".equalsIgnoreCase(r.getTransactionType())) debits += amount;
        }
        result.put("accountingCredits", credits);
        result.put("accountingDebits", debits);

        // breakdown by record type
        List<Map<String, Object>> typeList = new ArrayList<>();
        for (Map.Entry<String, double[]> e : byType.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("type", e.getKey());
            row.put("count", (long) e.getValue()[0]);
            row.put("total", e.getValue()[1]);
            typeList.add(row);
        }
        result.put("byType", typeList);

        // revenue vs expenses for the last six months
        List<Map<String, Object>> monthList = new ArrayList<>();
        for (Map.Entry<YearMonth, double[]> e : monthly.entrySet()) {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("month", e.getKey().toString());
            row.put("revenue", e.getValue()[0]);
            row.put("expenses", e.getValue()[1]);
            monthList.add(row);
        }
        result.put("monthly", monthList);

        // latest records
        List<Transaction> recent = new ArrayList<>(transactions);
        recent.sort(Comparator
                .comparing((Transaction t) -> t.getDate() == null ? LocalDateTime.MIN : t.getDate())
                .thenComparing(Transaction::getId)
                .reversed());
        result.put("recentTransactions", recent.size() > 8 ? recent.subList(0, 8) : recent);

        return result;
    }

    public List<Budget> getBudgetReport() {
        return budgetRepository.findAll();
    }
}
