# StockWise — Inventory Forecasting & Purchase Management

## Overview

StockWise is a full-stack inventory application for tracking stock movements, managing suppliers and purchase orders, and estimating future stock requirements.

## Features

- Supplier and product management
- Purchase order creation and receipt
- Stock-in and stock-out recording
- Atomic stock updates when receiving purchase orders
- Admin and staff access roles
- Demand forecasting using a 30-day moving average

## Technology Stack

Java 21, Spring Boot 3.5.8, Spring Security, JWT, JPA, MySQL, React, Recharts, Maven.

## Local Setup (Windows)

Prerequisites: Java 21, MySQL, Node.js and npm, Maven or Maven Wrapper, Git.

Create the database in MySQL:

```sql
CREATE DATABASE IF NOT EXISTS inventory_db;
```

From the repository root, configure the environment and start the backend in PowerShell:

```powershell
$env:DB_URL='jdbc:mysql://localhost:3306/inventory_db'
$env:DB_USER='root'
$env:DB_PASSWORD=[System.Net.NetworkCredential]::new('',([System.Net.NetworkCredential]::new('',(Read-Host 'MySQL password' -AsSecureString)).Password -AsSecureString)).Password
$env:JWT_SECRET=[guid]::NewGuid().ToString()+[guid]::NewGuid().ToString()
$env:ADMIN_PASSWORD=Read-Host 'Choose admin password' -MaskInput
$env:STAFF_PASSWORD=Read-Host 'Choose staff password' -MaskInput
.\mvnw.cmd spring-boot:run
```

Use installed Maven (`mvn`) if the Maven Wrapper is unavailable, or `.\mvnw.cmd` in place of `mvn` if the wrapper is present.

Demo accounts: `admin@example.com` and `staff@example.com`. Passwords are assigned when the accounts are first created. Use strong, distinct passwords and never commit credentials or JWT secrets. Changing the JWT secret invalidates existing tokens.

In a separate terminal, start the frontend:

```powershell
cd frontend
npm.cmd install
npm.cmd run dev
```

Frontend: http://localhost:5175. Backend: http://localhost:8082.

## Testing

Run backend tests from the repository root:

```powershell
.\mvnw.cmd clean test
```

Build the frontend from the `frontend` directory:

```powershell
npm.cmd run build
```

### Manual verification

Create a supplier and product. Record 100 units in and 30 out; verify 70 remain and the example forecast is 7 units. Check that excessive stock-out is rejected. Receive a purchase order for 20 units and verify 90 remain and duplicate receipt is rejected. Verify staff cannot perform admin-only actions.

## Current Limitations

Forecasting uses a simple moving average, not machine learning. Stock-out is treated as demand, and suggested purchases do not account for open orders. Hibernate schema auto-update is intended for local development. The application is a portfolio prototype, not production hardened.

## Author

Gopal Krishna Garnaik — [GitHub](https://github.com/gkgarnaik)
