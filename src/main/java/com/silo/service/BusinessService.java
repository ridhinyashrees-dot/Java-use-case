package com.silo.service;

import com.silo.entity.Customer;
import com.silo.entity.Transaction;
import com.silo.entity.Vendor;
import com.silo.exception.ResourceNotFoundException;
import com.silo.repository.CustomerRepository;
import com.silo.repository.TransactionRepository;
import com.silo.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class BusinessService {

    // SALE = sales order, PURCHASE = purchase order,
    // CUSTOMER_INVOICE / VENDOR_BILL = billing documents,
    // CUSTOMER_PAYMENT / VENDOR_PAYMENT = money received / paid
    public static final Set<String> TRANSACTION_TYPES = Set.of(
            "SALE", "PURCHASE", "CUSTOMER_INVOICE", "VENDOR_BILL",
            "CUSTOMER_PAYMENT", "VENDOR_PAYMENT");

    private final CustomerRepository customerRepository;
    private final VendorRepository vendorRepository;
    private final TransactionRepository transactionRepository;

    public BusinessService(CustomerRepository customerRepository,
                           VendorRepository vendorRepository,
                           TransactionRepository transactionRepository) {

        this.customerRepository = customerRepository;
        this.vendorRepository = vendorRepository;
        this.transactionRepository = transactionRepository;
    }

    // ---------------- CUSTOMERS ----------------

    public Customer addCustomer(Customer customer) {
        validateCustomer(customer);
        customer.setId(null);
        return customerRepository.save(customer);
    }

    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public Customer updateCustomer(Long id, Customer customer) {

        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found with ID: " + id));

        validateCustomer(customer);

        existing.setName(customer.getName());
        existing.setEmail(customer.getEmail());
        existing.setPhone(customer.getPhone());

        return customerRepository.save(existing);
    }

    public void deleteCustomer(Long id) {

        if (!customerRepository.existsById(id)) {
            throw new ResourceNotFoundException("Customer not found with ID: " + id);
        }
        customerRepository.deleteById(id);
    }

    private void validateCustomer(Customer customer) {
        requireText(customer.getName(), "Customer name");
    }

    // ---------------- VENDORS ----------------

    public Vendor addVendor(Vendor vendor) {
        validateVendor(vendor);
        vendor.setId(null);
        return vendorRepository.save(vendor);
    }

    public List<Vendor> getVendors() {
        return vendorRepository.findAll();
    }

    public Vendor updateVendor(Long id, Vendor vendor) {

        Vendor existing = vendorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vendor not found with ID: " + id));

        validateVendor(vendor);

        existing.setName(vendor.getName());
        existing.setContact(vendor.getContact());
        existing.setEmail(vendor.getEmail());
        existing.setServiceType(vendor.getServiceType());
        existing.setStatus(vendor.getStatus());

        return vendorRepository.save(existing);
    }

    public void deleteVendor(Long id) {

        if (!vendorRepository.existsById(id)) {
            throw new ResourceNotFoundException("Vendor not found with ID: " + id);
        }
        vendorRepository.deleteById(id);
    }

    private void validateVendor(Vendor vendor) {

        requireText(vendor.getName(), "Vendor name");

        if (vendor.getStatus() == null || vendor.getStatus().isBlank()) {
            vendor.setStatus("ACTIVE");
        }
        vendor.setStatus(vendor.getStatus().trim().toUpperCase());
    }

    // ---------------- TRANSACTIONS ----------------

    public Transaction addTransaction(Transaction transaction) {
        validateTransaction(transaction);
        transaction.setId(null);
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    public List<Transaction> getTransactionsByType(String type) {
        return transactionRepository.findByType(type.trim().toUpperCase());
    }

    public Transaction updateTransaction(Long id, Transaction transaction) {

        Transaction existing = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Record not found with ID: " + id));

        validateTransaction(transaction);

        existing.setType(transaction.getType());
        existing.setPartyName(transaction.getPartyName());
        existing.setDescription(transaction.getDescription());
        existing.setAmount(transaction.getAmount());
        existing.setStatus(transaction.getStatus());

        if (transaction.getDate() != null) {
            existing.setDate(transaction.getDate());
        }

        return transactionRepository.save(existing);
    }

    public void deleteTransaction(Long id) {

        if (!transactionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Record not found with ID: " + id);
        }
        transactionRepository.deleteById(id);
    }

    private void validateTransaction(Transaction t) {

        if (t.getType() == null || !TRANSACTION_TYPES.contains(t.getType().trim().toUpperCase())) {
            throw new IllegalArgumentException("Invalid record type.");
        }
        t.setType(t.getType().trim().toUpperCase());

        requireText(t.getPartyName(), "Party name");

        if (t.getAmount() == null || t.getAmount() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (t.getStatus() == null || t.getStatus().isBlank()) {
            t.setStatus("PENDING");
        }
        t.setStatus(t.getStatus().trim().toUpperCase());
    }

    private void requireText(String value, String label) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
    }
}
