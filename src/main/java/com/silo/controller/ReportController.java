package com.silo.controller;

import com.silo.entity.AccountingRecord;
import com.silo.entity.Budget;
import com.silo.service.FinanceService;
import com.silo.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin
public class ReportController {

    private final FinanceService financeService;
    private final ReportService reportService;

    public ReportController(FinanceService financeService,
                            ReportService reportService) {

        this.financeService = financeService;
        this.reportService = reportService;
    }

    // ---------------- ACCOUNTING ----------------

    @PostMapping("/accounting")
    public ResponseEntity<AccountingRecord> addAccountingRecord(@RequestBody AccountingRecord record) {
        return ResponseEntity.ok(financeService.addAccountingRecord(record));
    }

    @GetMapping("/accounting")
    public ResponseEntity<List<AccountingRecord>> getAccountingRecords() {
        return ResponseEntity.ok(financeService.getAccountingRecords());
    }

    @PutMapping("/accounting/{id}")
    public ResponseEntity<AccountingRecord> updateAccountingRecord(@PathVariable Long id,
                                                                   @RequestBody AccountingRecord record) {
        return ResponseEntity.ok(financeService.updateAccountingRecord(id, record));
    }

    @DeleteMapping("/accounting/{id}")
    public ResponseEntity<Map<String, String>> deleteAccountingRecord(@PathVariable Long id) {
        financeService.deleteAccountingRecord(id);
        return ResponseEntity.ok(Map.of("message", "Record deleted successfully"));
    }

    // ---------------- BUDGET ----------------

    @PostMapping("/budget")
    public ResponseEntity<Budget> addBudget(@RequestBody Budget budget) {
        return ResponseEntity.ok(financeService.addBudget(budget));
    }

    @GetMapping("/budget")
    public ResponseEntity<List<Budget>> getBudgets() {
        return ResponseEntity.ok(financeService.getBudgets());
    }

    @PutMapping("/budget/{id}")
    public ResponseEntity<Budget> updateBudget(@PathVariable Long id, @RequestBody Budget budget) {
        return ResponseEntity.ok(financeService.updateBudget(id, budget));
    }

    @DeleteMapping("/budget/{id}")
    public ResponseEntity<Map<String, String>> deleteBudget(@PathVariable Long id) {
        financeService.deleteBudget(id);
        return ResponseEntity.ok(Map.of("message", "Budget deleted successfully"));
    }

    // ---------------- DASHBOARD / REPORTS ----------------

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard() {
        return ResponseEntity.ok(reportService.getDashboardSummary());
    }

    @GetMapping("/budget-report")
    public ResponseEntity<List<Budget>> budgetReport() {
        return ResponseEntity.ok(reportService.getBudgetReport());
    }
}
