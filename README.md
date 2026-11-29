# GridSilo - Grain Silo Management

A web application for managing grain silos, sensor readings, aeration, customers, vendors,
sales, purchases, invoices, bills, payments, accounting and reports.

**Stack:** Java 21 · Spring Boot 3 · Maven · MySQL · HTML / CSS / JavaScript

```
Browser (HTML/JS) → REST API → Controller → Service → Repository → Entity → MySQL
```

## Quick start (Windows)

1. Install **JDK 21** (e.g. Eclipse Temurin 21) and **MySQL 8** and make sure MySQL is running.
2. Extract the ZIP and open the `GridSilo_Complete` folder in **VS Code**.
3. Open a terminal in VS Code (`Ctrl + ~`) and run:

   ```powershell
   powershell -ExecutionPolicy Bypass -File .\run.ps1
   ```

4. The first time, enter your MySQL username and password. They are saved only on your computer in
   `config\local.properties` (never inside the source code).
5. Wait for the build to finish. The browser opens **http://localhost:8080** automatically.
   Stop the server with `Ctrl + C`.

`run.ps1` checks Java, downloads a private copy of Maven if you do not have it, checks MySQL,
then builds and starts the app. **The database and all tables are created automatically.**

### Without the script

```
mvn spring-boot:run
```
Set your MySQL login first, either by copying `config/local.properties.example` to
`config/local.properties`, or with the `DB_USERNAME` / `DB_PASSWORD` environment variables.

## Your data

* Database name: `grain_silo_management` (same as before). Existing tables and records are kept -
  the app only adds anything that is missing (`spring.jpa.hibernate.ddl-auto=update`).
* If **all** tables are empty (a brand-new database) a small set of sample records is added so the
  website is not blank. It never runs when any data exists. To turn it off, set
  `app.seed-demo-data=false` in `src/main/resources/application.properties`.
* `database/schema.sql` is an optional manual version of the table setup.

## Pages

| Page | What it does |
|---|---|
| Dashboard | Live totals, revenue vs expenses chart, silo conditions, alerts, recent transactions |
| Silo Management | Add / edit / delete silos with latest humidity and temperature |
| Telemetry | Record readings, trend chart per silo, delete readings |
| Aeration | Humidity checker (limit 65%) and aeration status of every silo |
| Customers / Vendors | Add / edit / delete, search and filter |
| Sales Orders / Purchase Orders | Orders to customers and from vendors |
| Invoices / Bills | Amounts owed to you / by you, with a **Mark paid** button |
| Payments | Money received from customers and paid to vendors |
| Accounting | Credit / debit ledger |
| Budget | Planned vs actual per facility, with chart |
| Reports | Profit & loss, monthly chart, budget report, CSV export, print |

How the numbers are calculated: **Revenue** = sales orders, **Expenses** = purchase orders,
**Receivables / Payables** = invoices / bills not yet marked *Paid*, **Cash** = payments.
(Everything is stored in the `transactions` table, separated by its `type` column.)

## REST API

| Area | Endpoints |
|---|---|
| Silos | `GET/POST /api/silos/units`, `GET/PUT/DELETE /api/silos/units/{id}` |
| Telemetry | `GET/POST /api/silos/telemetry`, `GET /api/silos/telemetry/latest`, `GET /api/silos/telemetry/{siloId}`, `DELETE /api/silos/telemetry/{id}` |
| Aeration | `GET /api/silos/aeration/check?humidity=70` |
| Customers | `GET/POST /api/business/customers`, `PUT/DELETE /api/business/customers/{id}` |
| Vendors | `GET/POST /api/business/vendors`, `PUT/DELETE /api/business/vendors/{id}` |
| Transactions | `GET/POST /api/business/transactions[?type=SALE]`, `PUT/DELETE /api/business/transactions/{id}` |
| Accounting | `GET/POST /api/reports/accounting`, `PUT/DELETE /api/reports/accounting/{id}` |
| Budget | `GET/POST /api/reports/budget`, `PUT/DELETE /api/reports/budget/{id}`, `GET /api/reports/budget-report` |
| Dashboard / reports | `GET /api/reports/dashboard` |

Transaction `type` values: `SALE`, `PURCHASE`, `CUSTOMER_INVOICE`, `VENDOR_BILL`, `CUSTOMER_PAYMENT`, `VENDOR_PAYMENT`.

## Project layout

```
src/main/java/com/silo/
  controller/   REST endpoints
  service/      business rules and validation
  repository/   Spring Data JPA repositories
  entity/       database tables
  exception/    JSON error handling
  config/       optional sample-data loader
src/main/resources/
  application.properties
  static/       the website (HTML, css/style.css, js/app.js, js/charts.js, js/trade.js)
config/         local MySQL login (created by run.ps1, not shared)
database/       optional schema.sql
run.ps1         Windows start script
```

## Troubleshooting

* **"Access denied for user"** - wrong MySQL login. Delete `config\local.properties` and run `run.ps1` again.
* **"MySQL is not running"** - start the MySQL service (`net start MySQL80` in an Administrator terminal).
* **Port 8080 in use** - close the other program or change `server.port` in `application.properties`.
* **Scripts are disabled** - use the full command from step 3 (it includes `-ExecutionPolicy Bypass`).
* **Old invoice records:** the previous Invoices page saved rows as `CUSTOMER_PAYMENT`; they now appear
  on the **Payments** page. New invoices are stored as `CUSTOMER_INVOICE`.
