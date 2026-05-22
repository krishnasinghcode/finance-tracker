# 💰 Personal Finance Tracker

A web application to log daily expenses by category, set monthly budgets, and get alerted when spending exceeds limits — built with Java, Spring Boot, and MySQL.

---

## 📸 Screenshots

### Dashboard — Monthly Overview
<img src="screenshots/dashboard.png" width="700"/>

### Add Expense
<img src="screenshots/add-expense.png" width="700"/>

### Budget Management
<img src="screenshots/budgets.png" width="700"/>

---

## ✨ Features

- Log expenses with title, amount, category, date, and note
- Categories: FOOD, TRAVEL, BILLS, ENTERTAINMENT, OTHER
- Set monthly budget limits per category
- Dashboard showing total monthly spend
- Category-wise breakdown with progress bars
- Overspending alerts when any category exceeds its budget
- Month/year navigation to view past months

---

## 🛠 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend Framework | Spring Boot 3 |
| Web Layer | Spring MVC |
| REST APIs | Spring REST |
| Database Access | JDBC (JdbcTemplate) |
| Database | MySQL 8 |
| Frontend | Thymeleaf + Bootstrap 5 |
| Testing | JUnit 5 + Mockito |
| Build Tool | Maven |

---

## 🗄 Database Schema

```
expenses    → stores all expense entries with category and date
budgets     → stores monthly budget limits per category
            → UNIQUE constraint on (category, month, year)
```

Key SQL features used:
- `SUM` + `GROUP BY` for category-wise aggregation
- `MONTH()` / `YEAR()` functions for period filtering
- `COALESCE` for safe null handling on totals
- `ENUM` types for category validation at DB level
- `UNIQUE KEY` constraint to prevent duplicate budgets

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+
- MySQL 8+

### Setup

**1. Clone the repository**
```bash
git clone https://github.com/krishnasinghcode/finance-tracker.git
cd finance-tracker
```

**2. Create the database**
```sql
CREATE DATABASE finance_tracker_db;
```

**3. Update database credentials**

Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/finance_tracker_db
spring.datasource.username=root
spring.datasource.password=your_password
```

**4. Run the application**
```bash
mvn spring-boot:run
```

**5. Open in browser**
```
http://localhost:8080
```

> Tables and sample data are loaded automatically on first run.

---

## 🧪 Running Tests

```bash
mvn test
```

Tests cover:
- Expense validation (empty title, zero amount, invalid category)
- Over-budget flagging logic
- Under-budget not flagged
- Multiple categories — only over-budget ones returned in alerts
- Budget update vs create logic (upsert behaviour)

---

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/financetracker/
│   │   ├── FinanceTrackerApplication.java
│   │   ├── model/          # Expense, Budget, CategorySummary
│   │   ├── repository/     # JDBC data access (ExpenseRepository, BudgetRepository)
│   │   ├── service/        # Business logic (ExpenseService, BudgetService)
│   │   └── controller/     # Spring MVC (DashboardController, ExpenseController, BudgetController)
│   └── resources/
│       ├── schema.sql      # DDL — table creation
│       ├── data.sql        # DML — sample data
│       ├── application.properties
│       └── templates/      # Thymeleaf HTML templates
└── test/
    └── java/com/financetracker/service/
        ├── ExpenseServiceTest.java
        └── BudgetServiceTest.java
```

---

## 💡 How It Works

**Expense Logging:** Each expense is stored with a category and date. The dashboard filters by the selected month and year using MySQL's `MONTH()` and `YEAR()` functions.

**Budget Tracking:** Budgets are set per category per month. A `UNIQUE` constraint prevents duplicates — setting a budget twice updates the existing one.

**Overspending Alerts:** The app runs a `SUM + GROUP BY` aggregation query per month, then compares each category total against its budget. Any category where spent > limit triggers a red alert banner on the dashboard.

**Progress Bars:** Each category shows a progress bar — green when under budget, red when over.

---

## 📬 Contact

Made by [Krishna Singh](https://linkedin.com/in/krishnasinghdev)  
GitHub: [@krishnasinghcode](https://github.com/krishnasinghcode)