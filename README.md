# 💳 RevPay - Digital Payment System

RevPay is a secure digital payment system developed using **Java and MySQL**.  
It allows users to send money, request payments, manage wallets, generate invoices, and receive notifications.

---

## 🚀 Features

- 👤 User Registration & Login
- 🔐 Secure Authentication
- 💼 Wallet Management
- 💸 Money Transfer
- 📩 Money Request System
- 🧾 Invoice Generation
- 🏦 Loan Management
- 🔔 Notification System
- 💳 Payment Methods
- 📊 Transaction History

---

## 🛠️ Technologies Used

| Technology | Purpose |
|------------|----------|
| Java | Backend Development |
| MySQL | Database |
| JDBC | Database Connectivity |
| Log4j | Logging System |
| JUnit | Unit Testing |
| Git | Version Control |
| GitHub | Project Hosting |

---

## 📊 Logging & Testing

### 🔹 Logging (Log4j)
- Used Apache Log4j for application logging
- Logs system events, errors, and transactions
- Helps in debugging and monitoring

### 🔹 Unit Testing (JUnit)
- Used JUnit for writing unit test cases
- Ensures code reliability
- Tests service and utility classes


## 📂 Project Structure
src/
 ├── resources/
 │    └── log4j2.xml ✅
 │
 ├── revpay/
 │
 │   ├── app/        ✅ (Main Layer)
 │   │   ├── RevPayApp
 │   │   └── TestDB
 │
 │   ├── dao/        ✅ (DAO Layer)
 │   │   ├── CardDAO
 │   │   ├── InvoiceDAO
 │   │   ├── LoanDAO
 │   │   └── ...
 │
 │   ├── model/      ✅ (Entities)
 │   │   ├── User
 │   │   ├── Wallet
 │   │   └── ...
 │
 │   ├── security/   ✅ (Security Layer)
 │   │   ├── OTPService
 │   │   ├── PasswordUtil
 │   │   └── ...
 │
 │   ├── service/    ✅ (Business Logic)
 │   │   ├── AuthService
 │   │   ├── PaymentService
 │   │   └── ...
 │
 │   └── util/       ✅ (Utilities)
 │
 ├── database.sql    ✅
 ├── pptx            ✅
 └── .gitignore      ✅

