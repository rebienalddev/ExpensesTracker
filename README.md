# Personal Expense Tracker

A desktop financial management system built with Java Swing adhering to Object-Oriented Programming (OOP) principles. It allows users to record daily expenses, categorize transactions, track monthly budgets, and analyze spending through a graphical interface.

---

## Direct File Links and OOP Concepts

1. Encapsulation:
src/model/Expense.java
- All properties (id, title, category, amount, date, notes) are marked private.
- Public getters and setters safeguard internal state and enforce validation.

2. Abstraction & Single Responsibility:
src/model/ExpenseManager.java
- Business calculations, transaction updates, and CSV storage are abstracted from the UI.
- Returns defensive list copies to protect internal data collections.

3. Inheritance:
src/ui/MainFrame.java
- MainFrame extends JFrame to inherit window behaviors, lifecycle methods, and event processing.

4. Composition:
src/ui/MainFrame.java
- Holds a private ExpenseManager instance (Has-A relationship) to handle all backend operations.

5. Polymorphism:
src/ui/MainFrame.java
- Overrides DefaultTableCellRenderer to dynamically customize text alignment, styling, and row backgrounds.

6. Application Entry Point:
src/Main.java
- Sets global subpixel font anti-aliasing and launches MainFrame safely on Swing Event Dispatch Thread (EDT).

---

## Project Structure

Expenses/
├── src/
│   ├── Main.java               # Application bootstrap and runtime configuration
│   ├── model/
│   │   ├── Expense.java        # Encapsulated data entity representing a single expense record
│   │   └── ExpenseManager.java # Data controller handling business logic and persistence
│   └── ui/
│       └── MainFrame.java      # Main graphical interface and Swing view components
├── bin/                        # Compiled bytecode (.class files)
├── ExpensesTracker.jar         # Standalone executable JAR package
└── README.md                   # System documentation and codebase breakdown

---

## File Breakdown and Architecture

### 1. src/model/Expense.java
Role: Model Entity  
OOP Principle: Encapsulation  
- Represents an individual financial expense item.
- Encapsulates private fields:
  - id (int): Unique record identifier.
  - title (String): Description or item name.
  - category (String): Classification (Food & Dining, Transportation, Utilities, etc.).
  - amount (double): Cost in Philippine Pesos (PHP).
  - date (LocalDate): Transaction date.
  - notes (String): Optional context or remarks.
- Provides public getters and setters to protect internal state while allowing controlled data modification.

---

### 2. src/model/ExpenseManager.java
Role: Controller / Business Logic  
OOP Principle: Abstraction & Separation of Concerns  
- Centralizes all business rules, mathematical computations, and persistence operations.
- Decouples file I/O operations from the UI so changes in storage do not break the interface.
- Core functions:
  - addExpense(...): Creates a new Expense instance and triggers automated file save.
  - updateExpense(...): Searches by ID, modifies record fields, and saves updates.
  - deleteExpense(...): Removes an expense matching the specified ID.
  - getTotalExpenses(): Calculates total expenditure using Java streams.
  - getRemainingBudget(): Computes remaining balance relative to the user-defined budget.
  - loadData() & saveData(): Handles local disk storage (~/.expenses_data/expenses.csv) ensuring data persists across restarts.

---

### 3. src/ui/MainFrame.java
Role: Presentation Layer (GUI)  
OOP Principles: Inheritance, Composition, Polymorphism  
- Inheritance: Extends javax.swing.JFrame to create and customize the desktop window.
- Composition: Holds an instance of ExpenseManager to coordinate user actions with data state.
- Polymorphism: Overrides DefaultTableCellRenderer to customize table cell typography, right-align monetary values, and alternate row backgrounds.
- Divided into three functional sections:
  1. Dashboard & Overview: KPI summary cards (Allocated Budget, Total Expenses, Remaining Balance) and an interactive budget utilization progress bar.
  2. Expenses Entry Form: Form inputs with positive number and date validation; contains only Add Expense and Clear Form buttons.
  3. Expense Records & History: Searchable and filterable data table paired with Update Record (via a modal dialog) and Delete Record buttons.

---

### 4. src/Main.java
Role: Entry Point  
- Initializes the Java virtual machine environment.
- Sets global subpixel font anti-aliasing properties (awt.useSystemAAFontSettings and swing.aatext).
- Enforces cross-platform look-and-feel to prevent OS dark-mode conflicts.
- Safely initializes MainFrame on the Swing Event Dispatch Thread (EDT) via SwingUtilities.invokeLater.

---

## How to Run the Application

### Option 1: Standalone Executable JAR (Recommended)
Open a terminal and run:
java -jar ExpensesTracker.jar

### Option 2: Run via Compiled Classes
java -cp bin Main

### Option 3: Compile and Run from Source
javac -d bin -sourcepath src src/model/*.java src/ui/*.java src/Main.java
java -cp bin Main

### Option 4: In Visual Studio Code
1. Open the project folder in VS Code.
2. Open src/Main.java.
3. Press F5 or click the Run button at the top right.
