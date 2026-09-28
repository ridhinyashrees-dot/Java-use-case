package com.silo.service;

import com.silo.entity.Customer;
import com.silo.entity.Transaction;
import com.silo.entity.Vendor;
import com.silo.repository.CustomerRepository;
import com.silo.repository.TransactionRepository;
import com.silo.repository.VendorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BusinessService {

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

    public Customer addCustomer(Customer customer) {
        return customerRepository.save(customer);
    }

    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public Vendor addVendor(Vendor vendor) {
        return vendorRepository.save(vendor);
    }

    public List<Vendor> getVendors() {
        return vendorRepository.findAll();
    }

    public Transaction addTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }
}