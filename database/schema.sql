-- ============================================================
-- GridSilo - MySQL database setup (OPTIONAL)
--
-- You do NOT need to run this file: the application creates the
-- database and all tables automatically on first start.
-- Use it only if you prefer to prepare the database by hand.
-- It never deletes or changes existing data.
-- ============================================================

CREATE DATABASE IF NOT EXISTS grain_silo_management
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE grain_silo_management;

CREATE TABLE IF NOT EXISTS silo_units (
  id         BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  silo_name  VARCHAR(255),
  location   VARCHAR(255),
  capacity   DOUBLE,
  status     VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS telemetry (
  id           BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  silo_id      BIGINT,
  temperature  DOUBLE,
  humidity     DOUBLE,
  status       VARCHAR(255),
  timestamp    DATETIME(6)
);

CREATE TABLE IF NOT EXISTS customer (
  id     BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name   VARCHAR(255),
  email  VARCHAR(255),
  phone  VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS vendors (
  id            BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  name          VARCHAR(255),
  contact       VARCHAR(255),
  email         VARCHAR(255),
  service_type  VARCHAR(255),
  status        VARCHAR(255)
);

-- Sales, purchases, invoices, bills and payments.
-- type = SALE | PURCHASE | CUSTOMER_INVOICE | VENDOR_BILL | CUSTOMER_PAYMENT | VENDOR_PAYMENT
CREATE TABLE IF NOT EXISTS transactions (
  id           BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  type         VARCHAR(255),
  party_name   VARCHAR(255),
  description  VARCHAR(255),
  amount       DOUBLE,
  status       VARCHAR(255),
  date         DATETIME(6)
);

CREATE TABLE IF NOT EXISTS accounting_records (
  id                BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  account_type      VARCHAR(255),
  description       VARCHAR(255),
  amount            DOUBLE,
  transaction_type  VARCHAR(255),
  date              DATETIME(6)
);

CREATE TABLE IF NOT EXISTS budgets (
  id             BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
  facility_name  VARCHAR(255),
  planned_amount DOUBLE,
  actual_amount  DOUBLE,
  variance       DOUBLE
);
