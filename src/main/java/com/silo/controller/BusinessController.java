package com.silo.controller;

import com.silo.entity.Customer;
import com.silo.entity.Transaction;
import com.silo.entity.Vendor;
import com.silo.service.BusinessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/business")
@CrossOrigin
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    // ---------------- CUSTOMERS ----------------

    @PostMapping("/customers")
    public ResponseEntity<Customer> addCustomer(@RequestBody Customer customer) {
        return ResponseEntity.ok(businessService.addCustomer(customer));
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getCustomers() {
        return ResponseEntity.ok(businessService.getCustomers());
    }

    @PutMapping("/customers/{id}")
    public ResponseEntity<Customer> updateCustomer(@PathVariable Long id,
                                                   @RequestBody Customer customer) {
        return ResponseEntity.ok(businessService.updateCustomer(id, customer));
    }

    @DeleteMapping("/customers/{id}")
    public ResponseEntity<Map<String, String>> deleteCustomer(@PathVariable Long id) {
        businessService.deleteCustomer(id);
        return ResponseEntity.ok(Map.of("message", "Customer deleted successfully"));
    }

    // ---------------- VENDORS ----------------

    @PostMapping("/vendors")
    public ResponseEntity<Vendor> addVendor(@RequestBody Vendor vendor) {
        return ResponseEntity.ok(businessService.addVendor(vendor));
    }

    @GetMapping("/vendors")
    public ResponseEntity<List<Vendor>> getVendors() {
        return ResponseEntity.ok(businessService.getVendors());
    }

    @PutMapping("/vendors/{id}")
    public ResponseEntity<Vendor> updateVendor(@PathVariable Long id,
                                               @RequestBody Vendor vendor) {
        return ResponseEntity.ok(businessService.updateVendor(id, vendor));
    }

    @DeleteMapping("/vendors/{id}")
    public ResponseEntity<Map<String, String>> deleteVendor(@PathVariable Long id) {
        businessService.deleteVendor(id);
        return ResponseEntity.ok(Map.of("message", "Vendor deleted successfully"));
    }

    // ---------------- TRANSACTIONS ----------------
    // sales, purchases, invoices, bills and payments

    @PostMapping("/transactions")
    public ResponseEntity<Transaction> addTransaction(@RequestBody Transaction transaction) {
        return ResponseEntity.ok(businessService.addTransaction(transaction));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactions(
            @RequestParam(required = false) String type) {

        if (type != null && !type.isBlank()) {
            return ResponseEntity.ok(businessService.getTransactionsByType(type));
        }
        return ResponseEntity.ok(businessService.getTransactions());
    }

    @PutMapping("/transactions/{id}")
    public ResponseEntity<Transaction> updateTransaction(@PathVariable Long id,
                                                         @RequestBody Transaction transaction) {
        return ResponseEntity.ok(businessService.updateTransaction(id, transaction));
    }

    @DeleteMapping("/transactions/{id}")
    public ResponseEntity<Map<String, String>> deleteTransaction(@PathVariable Long id) {
        businessService.deleteTransaction(id);
        return ResponseEntity.ok(Map.of("message", "Record deleted successfully"));
    }
}
