# 💸 CashDash - Personal Finance Manager

**CashDash** is a modern, lightweight Java application designed to help users track their income and expenses efficiently. Built with Java Swing and a custom modern UI design, it offers a clean dashboard to manage personal finances without the complexity of heavy software.

![Project Status](https://img.shields.io/badge/Status-Active-success)
![Java Version](https://img.shields.io/badge/Java-Swing-orange)

## ✨ Features

* **📊 Smart Dashboard:** Real-time calculation of Total Income, Total Expense, and Current Balance.
* **🎨 Modern UI:** A clean, flat interface with a custom color palette (Emerald Green for income, Red for expenses).
* **📅 Transaction History:** View all past transactions in a scrollable, formatted table.
* **🔍 Advanced Filtering:** Filter transaction history by Month and Year.
* **💾 Data Persistence:** Automatically saves all data locally (`cashdash_data.dat`), so your records are never lost.
* **📉 Reports:** Generate simple text-based summaries of expenses by category.

## 🛠️ Tech Stack

* **Language:** Java (JDK 8+)
* **GUI Framework:** Java Swing (Standard Library)
* **Storage:** Java Serialization (File I/O)
* **IDE:** IntelliJ IDEA / Eclipse

## 🚀 How to Run

### Option 1: Run the JAR file (Easiest)
1.  Download the latest release from the Releases tab.
2.  Make sure you have Java installed.
3.  Double-click `CashDash.jar` to launch.

### Option 2: Run from Source
1.  Clone this repository:
    ```bash
    git clone [https://github.com/YourUsername/CashDash.git](https://github.com/YourUsername/CashDash.git)
    ```
2.  Open the project in **IntelliJ IDEA** or **Eclipse**.
3.  Run the `CashDash.java` file.

## 📂 Project Structure

```text
src/
├── CashDash.java        // Main Application & UI Logic
├── Transaction.java     // Data Model
├── DataManager.java     // File Handling (Save/Load)
└── FinanceCalculator.java // Math Logic