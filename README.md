# 💰 Budget Flow – Personal Budget Planner

A Java-based desktop application designed to help users manage their personal finances by tracking income, expenses, monthly budgets, and financial reports.

Budget Flow provides a simple and interactive interface to monitor spending habits and maintain better financial control.

## ✨ Features

- **User Registration & Login** – Secure user authentication.
- **Password Hashing** – Protects user passwords.
- **Dashboard** – Displays an overview of personal finances.
- **Income Management** – Add, edit, and delete income records.
- **Expense Management** – Track and manage daily expenses.
- **Transaction History** – View previously recorded transactions.
- **Monthly Budget Management** – Set and monitor monthly budgets.
- **Financial Reports** – Visualize expenses using Pie Charts and Bar Charts.
- **Database Integration** – Store financial records using MySQL.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Graphical User Interface |
| MySQL | Database management |
| JDBC | Database connectivity |
| Maven | Dependency and build management |
| Git & GitHub | Version control |

## 📂 Project Structure

```text
personal-budget-planner/
│
├── .mvn/
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/
│   │           └── budgetplanner/
│   │               ├── App.java
│   │               ├── BudgetFrame.java
│   │               ├── DBConnection.java
│   │               ├── DashboardFrame.java
│   │               ├── LoginFrame.java
│   │               ├── PasswordUtil.java
│   │               ├── RegisterFrame.java
│   │               ├── ReportsFrame.java
│   │               ├── TransactionFrame.java
│   │               └── TransactionHistoryFrame.java
│   │
│   └── test/
│
├── pom.xml
└── README.md
```

## ⚙️ Installation & Setup

### Prerequisites

Make sure you have installed:

- Java JDK
- Apache Maven
- MySQL Server 8.0+
- MySQL Workbench (optional)
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/Mysterymelody/Budget-Flow.git
```

### 2. Open the Project

Open the cloned project folder using VS Code or your preferred Java IDE.

### 3. Configure MySQL Database

Create the database in MySQL:

```sql
CREATE DATABASE personal_budget_planner;
```

Ensure the required application tables are created with the schema expected by the application.

### 4. Configure Environment Variables

Set the following environment variables on your system:

```text
DB_USER=root
DB_PASSWORD=your_mysql_password
```

Replace `your_mysql_password` with your own MySQL password.

**Security Note:** Never upload your actual database password to GitHub.

### 5. Build the Project

Open the terminal inside the project directory and run:

```bash
mvn clean package
```

### 6. Run the Application

Open `App.java` in your Java IDE and run the main method.

## 🗄️ Database

Database Name: `personal_budget_planner`

Main database tables:

- Users
- Categories
- Transactions
- Budgets

The database stores user information, transaction records, categories, and monthly budget information.

## 🎯 Project Objective

The primary objective of Budget Flow is to provide an accessible personal finance management solution that helps users understand their spending patterns, manage monthly budgets, and make better financial decisions.

## 🔮 Future Enhancements

- Export financial reports as PDF.
- Add monthly spending notifications.
- Introduce savings goals.
- Add interactive financial analytics.
- Improve UI customization.

## 👨‍💻 Developer

**Developed as a Java and MySQL project.**

GitHub: [Mysterymelody](https://github.com/Mysterymelody)

---

⭐ If you find this project interesting, feel free to explore the repository!