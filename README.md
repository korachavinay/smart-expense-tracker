# 💰 Smart Expense Tracker

A console-based personal finance manager written in **Java**. It lets you record
transactions, categorize spending, set monthly budgets, and view analytics — all
from a clean, colorized command-line interface, with data persisted to CSV files
between runs.

---

## ✨ Features

| # | Feature | Details |
|---|---------|---------|
| 1 | Add transactions | Description, amount, category, date — with input validation |
| 2 | View all transactions | Neatly aligned table view |
| 3 | Filter by category | e.g., show only "Food" expenses |
| 4 | Search | Keyword search across description & category |
| 5 | Monthly budgets | Set a budget per category |
| 6 | Budget status | Color-coded progress bars (green → yellow → red) |
| 7 | Monthly summary | Spend per month with a visual bar chart |
| 8 | Statistics | Total spent, average per entry, top 5 expenses, category breakdown |
| 9 | Delete transaction | Remove by transaction ID |
| 10 | Export report | Writes a plain-text summary to `data/report.txt` |

Data survives restarts — everything is saved to `data/expenses.csv` and
`data/budgets.csv` automatically after every change.

---

## 🏗️ Project Architecture

The project follows a simple **layered / MVC-style** structure instead of one
giant class, which is what a reviewer or professor expects from a
"professional" submission:

```
SmartExpenseTracker/
├── src/
│   └── com/expensetracker/
│       ├── Main.java              # UI layer: menu loop, input prompts, output formatting
│       ├── model/
│       │   └── Transaction.java   # Immutable data class + CSV (de)serialization
│       ├── service/
│       │   └── ExpenseManager.java# Business logic: CRUD, budgeting, stats, persistence
│       └── util/
│           └── ConsoleUI.java     # ANSI colors, banners, progress bars, table styling
├── data/                          # Auto-generated CSV data (gitignored)
├── .vscode/
│   ├── launch.json                # One-click "Run" config for VS Code
│   └── settings.json              # Tells the Java extension where src/bin live
├── .gitignore
└── README.md
```

**Why this matters for your project:** separating `model` / `service` / `util` /
UI is exactly the kind of structure a professional Java codebase uses, and it's
an easy thing to point to and explain in an interview or viva ("Main only
handles I/O, ExpenseManager owns all business logic, Transaction is an
immutable model").

---

## 🖥️ Setting It Up in VS Code (Step by Step)

### 1. Install prerequisites
- **JDK 17 or newer** — [Adoptium Temurin](https://adoptium.net/) is a good free option.
  Verify with:
  ```
  java -version
  javac -version
  ```
- **VS Code** — [download here](https://code.visualstudio.com/).
- **Extension Pack for Java** (by Microsoft) — open VS Code → Extensions
  (`Ctrl+Shift+X`) → search "Extension Pack for Java" → Install.
  This single pack gives you IntelliSense, the Run/Debug buttons, and project
  management for Java.

### 2. Open the project
- Unzip `SmartExpenseTracker.zip`.
- In VS Code: **File → Open Folder…** → select the unzipped `SmartExpenseTracker` folder
  (the one containing `src`, `.vscode`, `README.md`).
- Wait a few seconds — the Java extension will index the project (watch the
  bottom status bar).

### 3. Run it
You have three easy options:
- **Option A (recommended):** open `src/com/expensetracker/Main.java`, then click
  the **▶ Run** button that appears above `public static void main(...)`.
- **Option B:** press `F5` to launch using the included `.vscode/launch.json`.
- **Option C (terminal, no extension needed):**
  ```bash
  cd SmartExpenseTracker
  javac -d bin $(find src -name "*.java")     # compile
  java -cp bin com.expensetracker.Main         # run
  ```
  On Windows (PowerShell), replace the compile line with:
  ```powershell
  javac -d bin (Get-ChildItem -Recurse -Filter *.java -Path src).FullName
  java -cp bin com.expensetracker.Main
  ```

### 4. Use it
Run it from a folder you can write to (VS Code's integrated terminal is fine).
A `data/` folder will be created automatically the first time you add a
transaction or set a budget — that's where your CSV files and exported report
live.

> **Tip:** If colors show up as garbled text instead of colors on Windows
> `cmd.exe`, run it from VS Code's integrated terminal or from **Windows
> Terminal** / PowerShell instead — both support ANSI colors out of the box.

---

## 📸 Example Session

```
==================================================================
  MAIN MENU
------------------------------------------------------------------
   1. Add transaction
   2. View all transactions
   ...
   0. Exit
==================================================================
  Select an option: 1

  Add a New Transaction
----------------------------------------------------------------
  Description: Grocery shopping
  Amount (Rs.): 1250
  Category (e.g., Food, Travel, Rent): Food
  Date (YYYY-MM-DD, blank = today):
  ✔ Transaction recorded: [T0001] Grocery shopping         Rs.1250.00  Food           2026-07-27
```

Budget status uses a colored bar so you can see spend-vs-budget at a glance:

```
  Food           Rs.1250.00 spent of Rs.5000.00     █████░░░░░░░░░░░░░░░
```

---

## 🧠 How to Explain This Project (for your viva/interview)

- **Layered design:** `Main` (UI) → `ExpenseManager` (service/business logic) →
  `Transaction` (model). This separation of concerns is a core OOP/software
  engineering principle.
- **Persistence:** transactions and budgets are serialized to CSV manually
  (no external library), demonstrating file I/O, exception handling, and
  basic parsing.
- **Streams & Collections:** category breakdowns, top-expense sorting, and
  search all use the Java Streams API (`filter`, `sorted`, `collect`).
- **Defensive coding:** input validation on amounts/dates, `try/catch` around
  all file operations, and graceful handling of malformed CSV rows.

---

## 🚀 Possible Future Enhancements

- Swing/JavaFX GUI instead of console
- Export to Excel (`.xlsx`) or PDF reports
- Multi-user support with login
- Recurring transactions / reminders
- Currency conversion support

---

## 📄 License

This project was built for academic/portfolio purposes. Feel free to extend it.
