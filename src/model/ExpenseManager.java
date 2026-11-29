package model;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * OOP Concepts: Abstraction, Separation of Concerns, Single Responsibility
 * ExpenseManager acts as the business logic and data controller.
 * It encapsulates storage, CRUD operations, and budget calculations,
 * keeping UI code completely decoupled from underlying file operations.
 */
public class ExpenseManager {
    // In-memory list storing Expense model instances
    private List<Expense> expenses;
    
    // User budget configuration
    private double monthlyBudget;
    
    // Auto-increment counter for unique expense IDs
    private int nextId;
    
    // File handle for local persistence
    private final File dataFile;

    // Initializes local storage directory and loads saved expenses
    public ExpenseManager() {
        this.expenses = new ArrayList<>();
        this.monthlyBudget = 10000.0;
        this.nextId = 1;
        
        // Save database under ~/.expenses_data/expenses.csv
        String userHome = System.getProperty("user.home");
        File dir = new File(userHome, ".expenses_data");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        this.dataFile = new File(dir, "expenses.csv");
        loadData();
    }

    // Creates a new Expense instance and persists it to disk
    public synchronized void addExpense(String title, String category, double amount, LocalDate date, String notes) {
        Expense expense = new Expense(nextId++, title, category, amount, date, notes);
        expenses.add(expense);
        saveData();
    }

    // Finds an existing expense by ID and updates its properties
    public synchronized boolean updateExpense(int id, String title, String category, double amount, LocalDate date, String notes) {
        for (Expense exp : expenses) {
            if (exp.getId() == id) {
                exp.setTitle(title);
                exp.setCategory(category);
                exp.setAmount(amount);
                exp.setDate(date);
                exp.setNotes(notes);
                saveData();
                return true;
            }
        }
        return false;
    }

    // Removes an expense record matching the given ID
    public synchronized boolean deleteExpense(int id) {
        boolean removed = expenses.removeIf(exp -> exp.getId() == id);
        if (removed) {
            saveData();
        }
        return removed;
    }

    // Returns a defensive copy of the expenses list to protect internal state
    public synchronized List<Expense> getAllExpenses() {
        return new ArrayList<>(expenses);
    }

    // Calculates total money spent across all recorded expenses
    public synchronized double getTotalExpenses() {
        return expenses.stream().mapToDouble(Expense::getAmount).sum();
    }

    // Calculates remaining balance from current budget limit
    public synchronized double getRemainingBudget() {
        return monthlyBudget - getTotalExpenses();
    }

    public synchronized double getMonthlyBudget() {
        return monthlyBudget;
    }

    // Updates user budget limit and saves state
    public synchronized void setMonthlyBudget(double monthlyBudget) {
        this.monthlyBudget = monthlyBudget;
        saveData();
    }

    // Reads persisted records from local CSV file; populates initial sample data if new
    public synchronized void loadData() {
        if (!dataFile.exists()) {
            // Seed starting sample records for initial launch
            addExpense("Groceries & Snacks", "Food & Dining", 1250.0, LocalDate.now().minusDays(2), "Supermarket run");
            addExpense("Bus & Train Fare", "Transportation", 350.0, LocalDate.now().minusDays(1), "Commute pass");
            addExpense("Internet & Fiber Bill", "Utilities", 1500.0, LocalDate.now(), "Monthly broadband");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(dataFile))) {
            String line = br.readLine();
            // Parse budget header
            if (line != null && line.startsWith("BUDGET,")) {
                String[] budgetParts = line.split(",", 2);
                if (budgetParts.length > 1) {
                    try {
                        this.monthlyBudget = Double.parseDouble(budgetParts[1]);
                    } catch (NumberFormatException ignored) {}
                }
            }

            expenses.clear();
            int maxId = 0;
            // Parse delimited expense records
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 6) {
                    try {
                        int id = Integer.parseInt(parts[0]);
                        String title = parts[1];
                        String category = parts[2];
                        double amount = Double.parseDouble(parts[3]);
                        LocalDate date = LocalDate.parse(parts[4]);
                        String notes = parts[5];
                        expenses.add(new Expense(id, title, category, amount, date, notes));
                        if (id > maxId) maxId = id;
                    } catch (Exception ignored) {}
                }
            }
            this.nextId = maxId + 1;
        } catch (IOException e) {
            System.err.println("Failed to read expenses data: " + e.getMessage());
        }
    }

    // Persists budget and all expense entries to disk
    public synchronized void saveData() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(dataFile))) {
            pw.println("BUDGET," + monthlyBudget);
            for (Expense exp : expenses) {
                pw.println(exp.getId() + "|" +
                           exp.getTitle().replace("|", " ") + "|" +
                           exp.getCategory().replace("|", " ") + "|" +
                           exp.getAmount() + "|" +
                           exp.getDate() + "|" +
                           exp.getNotes().replace("|", " ").replace("\n", " "));
            }
        } catch (IOException e) {
            System.err.println("Failed to save expenses data: " + e.getMessage());
        }
    }
}
