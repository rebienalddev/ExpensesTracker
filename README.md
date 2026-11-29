# Personal Expense Tracker

A desktop financial management system made using Java Swing and Object-Oriented Programming (OOP). It allows users to record daily expenses, group transactions by category, manage monthly budgets, and check their spending through a graphical interface.

---

## Direct File Links and OOP Concepts

1. Encapsulation

src/model/Expense.java
- All data (id, title, category, amount, date, notes) are set to private.
- Public getters and setters allow safe access and changes to the data.

2. Abstraction
   
src/model/ExpenseManager.java
- Handles expense calculations, record updates, and CSV file storage separately from the GUI.
- Returns copied lists to protect the original stored data.

3. Inheritance

src/ui/MainFrame.java
- MainFrame extends JFrame to use its built-in window functions and features.

4. Polymorphism

src/ui/MainFrame.java
- Overrides DefaultTableCellRenderer to change text alignment, table appearance, and row colors.

5. Application Entry Point

src/Main.java
- Sets font smoothing settings and safely starts MainFrame using the Swing Event Dispatch Thread (EDT).

---

## Project Structure

Expenses/
├── src/
│   ├── Main.java               # Starts the application and sets its settings
│   ├── model/
│   │   ├── Expense.java        # Stores information about one expense
│   │   └── ExpenseManager.java # Handles expense operations and file storage
│   └── ui/
│       └── MainFrame.java      # Contains the graphical interface
├── bin/                        # Contains compiled Java files (.class)
├── ExpensesTracker.jar         # Application file that can run independently
└── README.md                   # Project guide and file explanations

---

## File Breakdown and Architecture

### 1. src/model/Expense.java

Role: Model Entity  
OOP Principle: Encapsulation

- Represents one expense record.
- Contains private data:
  - id (int): Unique ID for each record.
  - title (String): Expense name or description.
  - category (String): Expense group (Food & Dining, Transportation, Utilities, etc.).
  - amount (double): Cost in Philippine Pesos (PHP).
  - date (LocalDate): Date of the transaction.
  - notes (String): Optional comments or details.
- Uses public getters and setters to safely access and change data.

---

### 2. src/model/ExpenseManager.java

Role: Controller / Business Logic  
OOP Principle: Abstraction and Separation of Concerns

- Handles expense rules, calculations, record updates, and file storage.
- Keeps file operations separate from the GUI so changes to file storage will not affect the interface.
- Main functions:
  - addExpense(...): Creates a new expense record and automatically saves it.
  - updateExpense(...): Finds a record using its ID, changes its information, and saves the update.
  - deleteExpense(...): Removes an expense using its ID.
  - getTotalExpenses(): Calculates the total amount spent using Java streams.
  - getRemainingBudget(): Calculates how much money is left from the budget.
  - loadData() and saveData(): Load and save expense records to a local CSV file (~/.expenses_data/expenses.csv).

The saved data remains available even after closing and reopening the application.

---

### 3. src/ui/MainFrame.java

Role: Presentation Layer (GUI)  
OOP Principles: Inheritance, Polymorphism

- Inheritance: Extends javax.swing.JFrame to create the application window.
- Polymorphism: Overrides DefaultTableCellRenderer to change text appearance, align money values to the right, and apply different row colors.

The GUI has three main sections:

1. Dashboard and Overview
   - Allocated Budget
   - Total Expenses
   - Remaining Balance
   - Budget Progress Bar

2. Expense Entry Form
   - Allows users to enter expense details.
   - Checks if the amount is positive and the date is valid.
   - Contains Add Expense and Clear Form buttons.

3. Expense Records and History
   - Displays saved expenses in a table.
   - Allows users to search and filter records.
   - Contains Update Record and Delete Record buttons.
   - Uses a pop-up dialog box when updating a record.

---

### 4. src/Main.java

Role: Entry Point
- Starts the Java application.
- Sets font smoothing for clearer text.
- Sets the application's appearance to work properly across different operating systems.
- Uses SwingUtilities.invokeLater() to safely start MainFrame through the Swing Event Dispatch Thread (EDT).

---

## How to Run the Application

Option 1: JAR File
Double-click the JAR file or run this command in the terminal:
java -jar ExpensesTracker.jar

Option 2: Visual Studio Code
1. Open the project folder in VS Code.
2. Open src/Main.java.
3. Click the Run button.

Option 3: EXE File
Run the EXE file sent in the group chat (GC).

## Definitions Of Terms
- OOP (Object-Oriented Programming) - A way of programming that organizes code into objects and classes.
- Java Swing - A Java tool used to create desktop applications with buttons, tables, forms, and windows.
- GUI (Graphical User Interface) - The visual part of a program that users interact with.
- Encapsulation - Keeping data private and controlling how it can be accessed or changed.
- Abstraction - Hiding complicated processes and showing only the necessary functions.
- Inheritance - Allowing one class to use the properties and functions of another class.
- Polymorphism - Allowing a method or class to have different behaviors through overriding.
- Separation of Concerns - Dividing a program into different parts, with each part handling a specific task.
- Model Entity - A class that represents and stores information about something, such as an expense.
- Controller - A part of the program that handles operations and processes data.
- Business Logic - The rules and calculations that make the system work.
- CSV (Comma-Separated Values) - A file format used to save data in rows and columns, with commas separating the values.
- Getter - A method used to get or read a private value.
- Setter - A method used to change a private value.
- JFrame - A Java Swing class used to create an application window.
- DefaultTableCellRenderer - A Java class used to change the appearance of table cells.
- Override - Replacing an inherited method with a customized version.
- Java Streams - A Java feature used to process and calculate data, such as getting the total expenses.
- LocalDate - A Java class used to store dates without time.
- File I/O (Input/Output) - Reading data from and saving data to files.
- Data Persistence - Keeping saved data even after closing the application.
- JAR (Java Archive) - A file that packages Java program files so they can be run or shared.
- Bytecode (.class) - The compiled form of Java source code that the Java Virtual Machine can run.
- JVM (Java Virtual Machine) - The software that runs Java programs.
- EDT (Event Dispatch Thread) - The thread responsible for running Swing GUI tasks.
- SwingUtilities.invokeLater() - A method used to safely start GUI tasks on the EDT.
- Look and Feel - Controls how the application's buttons, windows, and other components look.
- Font Anti-Aliasing - A setting that makes text look smoother and less pixelated.
- Modal Dialog - A pop-up window that requires the user to respond before returning to the main window.
- KPI (Key Performance Indicator) - An important number used to monitor performance. In this system, it includes the allocated budget, total expenses, and remaining balance.
