package com.silo.controller;

import com.silo.entity.Customer;
import com.silo.entity.Transaction;
import com.silo.entity.Vendor;
import com.silo.service.BusinessService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<Customer> addCustomer(
            @RequestBody Customer customer) {

        return ResponseEntity.ok(
                businessService.addCustomer(customer)
        );
    }

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getCustomers() {

        return ResponseEntity.ok(
                businessService.getCustomers()
        );
    }

    // ---------------- VENDORS ----------------

    @PostMapping("/vendors")
    public ResponseEntity<Vendor> addVendor(
            @RequestBody Vendor vendor) {

        return ResponseEntity.ok(
                businessService.addVendor(vendor)
        );
    }

    @GetMapping("/vendors")
    public ResponseEntity<List<Vendor>> getVendors() {

        return ResponseEntity.ok(
                businessService.getVendors()
        );
    }

    // ---------------- TRANSACTIONS ----------------

    @PostMapping("/transactions")
    public ResponseEntity<Transaction> addTransaction(
            @RequestBody Transaction transaction) {

        return ResponseEntity.ok(
                businessService.addTransaction(transaction)
        );
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<Transaction>> getTransactions() {

        return ResponseEntity.ok(
                businessService.getTransactions()
        );
    }
}