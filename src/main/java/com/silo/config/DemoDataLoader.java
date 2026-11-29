package com.silo.config;

import com.silo.entity.*;
import com.silo.repository.*;
import com.silo.service.SiloService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Adds a small set of sample rows so a brand-new, EMPTY database
 * does not show an empty website. It does nothing if the database
 * already contains any data, so existing records are never touched.
 *
 * Turn it off with:  app.seed-demo-data=false
 */
@Component
@ConditionalOnProperty(name = "app.seed-demo-data", havingValue = "true", matchIfMissing = true)
public class DemoDataLoader implements CommandLineRunner {

    private final SiloUnitRepository silos;
    private final TelemetryRepository telemetry;
    private final CustomerRepository customers;
    private final VendorRepository vendors;
    private final TransactionRepository transactions;
    private final AccountingRecordRepository accounting;
    private final BudgetRepository budgets;

    public DemoDataLoader(SiloUnitRepository silos, TelemetryRepository telemetry,
                          CustomerRepository customers, VendorRepository vendors,
                          TransactionRepository transactions,
                          AccountingRecordRepository accounting, BudgetRepository budgets) {
        this.silos = silos;
        this.telemetry = telemetry;
        this.customers = customers;
        this.vendors = vendors;
        this.transactions = transactions;
        this.accounting = accounting;
        this.budgets = budgets;
    }

    @Override
    public void run(String... args) {

        boolean empty = silos.count() == 0 && telemetry.count() == 0
                && customers.count() == 0 && vendors.count() == 0
                && transactions.count() == 0 && accounting.count() == 0
                && budgets.count() == 0;

        if (!empty) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();

        // ----- silos -----
        List<SiloUnit> savedSilos = silos.saveAll(List.of(
                new SiloUnit("Silo A1", "North Yard", 5000.0, "ACTIVE"),
                new SiloUnit("Silo A2", "North Yard", 5000.0, "ACTIVE"),
                new SiloUnit("Silo B1", "East Field", 3500.0, "ACTIVE"),
                new SiloUnit("Silo B2", "East Field", 3500.0, "MAINTENANCE"),
                new SiloUnit("Silo C1", "River Depot", 8000.0, "INACTIVE")));

        // ----- telemetry (6 readings per active silo; humidity changes per silo) -----
        double[][] profile = {{58, 24}, {68, 27}, {61, 25}};
        for (int s = 0; s < 3; s++) {
            Long id = savedSilos.get(s).getId();
            for (int i = 5; i >= 0; i--) {
                double humidity = profile[s][0] + ((i * 7 + s * 3) % 5) - 2;
                double temp = profile[s][1] + ((i * 3 + s) % 4) * 0.5;
                String status = humidity > SiloService.HUMIDITY_THRESHOLD ? "AERATION REQUIRED" : "NORMAL";
                telemetry.save(new Telemetry(id, temp, humidity, status, now.minusHours(i * 6L)));
            }
        }

        // ----- customers & vendors -----
        for (String[] c : new String[][]{
                {"Green Valley Traders", "orders@greenvalley.example", "+91 98765 43210"},
                {"Sunrise Flour Mills", "buying@sunriseflour.example", "+91 98111 22334"},
                {"Harvest Foods Pvt Ltd", "accounts@harvestfoods.example", "+91 99887 66554"},
                {"Kisan Cooperative", "office@kisancoop.example", "+91 97000 11223"}}) {
            Customer customer = new Customer();
            customer.setName(c[0]);
            customer.setEmail(c[1]);
            customer.setPhone(c[2]);
            customers.save(customer);
        }

        vendors.saveAll(List.of(
                new Vendor("AgriTech Equipment", "+91 90000 11111", "sales@agritech.example", "Equipment", "ACTIVE"),
                new Vendor("SafeStore Maintenance", "+91 90000 22222", "service@safestore.example", "Maintenance", "ACTIVE"),
                new Vendor("PowerGrid Utilities", "+91 90000 33333", "billing@powergrid.example", "Electricity", "ACTIVE"),
                new Vendor("QuickMove Logistics", "+91 90000 44444", "ops@quickmove.example", "Transport", "INACTIVE")));

        // ----- transactions across the last six months -----
        String[] buyers = {"Green Valley Traders", "Sunrise Flour Mills", "Harvest Foods Pvt Ltd", "Kisan Cooperative"};
        String[] suppliers = {"AgriTech Equipment", "SafeStore Maintenance", "PowerGrid Utilities", "QuickMove Logistics"};
        for (int m = 5; m >= 0; m--) {
            LocalDateTime d = now.minusMonths(m).withDayOfMonth(Math.min(10, now.getDayOfMonth()));
            transactions.save(new Transaction("SALE", buyers[m % 4], "Wheat supply - lot " + (m + 1), 420000.0 + m * 35000, "COMPLETED", d));
            transactions.save(new Transaction("SALE", buyers[(m + 1) % 4], "Rice supply - lot " + (m + 1), 260000.0 + m * 18000, "COMPLETED", d.plusDays(4)));
            transactions.save(new Transaction("PURCHASE", suppliers[m % 4], "Operating purchase " + (m + 1), 150000.0 + m * 12000, "COMPLETED", d.plusDays(2)));
        }
        transactions.save(new Transaction("CUSTOMER_INVOICE", buyers[0], "Invoice for wheat lot 6", 455000.0, "PENDING", now.minusDays(9)));
        transactions.save(new Transaction("CUSTOMER_INVOICE", buyers[1], "Invoice for rice lot 5", 320000.0, "PAID", now.minusDays(25)));
        transactions.save(new Transaction("CUSTOMER_INVOICE", buyers[2], "Invoice for wheat lot 4", 210000.0, "PENDING", now.minusDays(3)));
        transactions.save(new Transaction("VENDOR_BILL", suppliers[2], "Electricity bill", 48500.0, "PENDING", now.minusDays(6)));
        transactions.save(new Transaction("VENDOR_BILL", suppliers[1], "Quarterly maintenance", 92000.0, "PAID", now.minusDays(30)));
        transactions.save(new Transaction("CUSTOMER_PAYMENT", buyers[1], "Payment for rice lot 5", 320000.0, "COMPLETED", now.minusDays(20)));
        transactions.save(new Transaction("VENDOR_PAYMENT", suppliers[1], "Payment for maintenance", 92000.0, "COMPLETED", now.minusDays(27)));

        // ----- accounting & budget -----
        accounting.save(new AccountingRecord("Income", "Grain sales receipts", 580000.0, "CREDIT", now.minusDays(14)));
        accounting.save(new AccountingRecord("Expense", "Electricity and fuel", 48500.0, "DEBIT", now.minusDays(8)));
        accounting.save(new AccountingRecord("Expense", "Silo maintenance", 92000.0, "DEBIT", now.minusDays(27)));
        accounting.save(new AccountingRecord("Asset", "New moisture sensors", 135000.0, "DEBIT", now.minusDays(40)));

        budgets.save(new Budget("North Yard", 600000.0, 512000.0));
        budgets.save(new Budget("East Field", 450000.0, 478500.0));
        budgets.save(new Budget("River Depot", 300000.0, 190000.0));
    }
}
