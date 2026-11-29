package ui;

import model.Expense;
import model.ExpenseManager;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicProgressBarUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Enumeration;
import java.util.List;
import javax.swing.plaf.FontUIResource;

/**
 * OOP Concepts: Inheritance, Polymorphism, Composition
 * MainFrame extends JFrame (Inheritance) and composes UI components,
 * holding an instance of ExpenseManager (Composition) to coordinate user interaction.
 */
public class MainFrame extends JFrame {
    // Encapsulated data controller
    private final ExpenseManager manager;

    // Design system color constants
    private static final Color BG_CANVAS = new Color(248, 250, 252);
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(203, 213, 225);
    private static final Color TEXT_MAIN = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);
    private static final Color PRIMARY_BTN = new Color(15, 23, 42);
    private static final Color DANGER_BTN = new Color(220, 38, 38);
    private static final Color SUCCESS_COLOR = new Color(22, 101, 52);
    private static final Color ROW_SELECTED = new Color(226, 232, 240);

    // Font cache for crisp TrueType font rendering
    private static Font regularFont;
    private static Font boldFont;

    static {
        // Loads native system Inter font dynamically to avoid blurry fallback fonts
        try {
            File regFile = new File("/usr/share/fonts/truetype/inter-zorin-os/Inter-Regular.ttf");
            File semiFile = new File("/usr/share/fonts/truetype/inter-zorin-os/Inter-SemiBold.ttf");
            if (regFile.exists() && semiFile.exists()) {
                regularFont = Font.createFont(Font.TRUETYPE_FONT, regFile);
                boldFont = Font.createFont(Font.TRUETYPE_FONT, semiFile);
                GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                ge.registerFont(regularFont);
                ge.registerFont(boldFont);
            }
        } catch (Exception e) {
            regularFont = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
            boldFont = new Font(Font.SANS_SERIF, Font.BOLD, 14);
        }
    }

    // Helper method to retrieve derived regular font
    public static Font getRegular(float size) {
        if (regularFont != null) {
            return regularFont.deriveFont(Font.PLAIN, size);
        }
        return new Font(Font.SANS_SERIF, Font.PLAIN, (int) size);
    }

    // Helper method to retrieve derived bold font
    public static Font getBold(float size) {
        if (boldFont != null) {
            return boldFont.deriveFont(Font.PLAIN, size);
        }
        return new Font(Font.SANS_SERIF, Font.BOLD, (int) size);
    }

    // Applies a uniform font size across all Swing UI manager defaults
    public static void applyGlobalUIFont(Font baseFont) {
        FontUIResource f = new FontUIResource(baseFont);
        Enumeration<Object> keys = UIManager.getDefaults().keys();
        while (keys.hasMoreElements()) {
            Object key = keys.nextElement();
            Object value = UIManager.get(key);
            if (value instanceof FontUIResource || (key != null && key.toString().endsWith(".font"))) {
                UIManager.put(key, f);
            }
        }
    }

    // Scaled font tokens
    private final Font fontTitle = getBold(22f);
    private final Font fontSubtitle = getRegular(14f);
    private final Font fontHeader = getBold(17f);
    private final Font fontLabel = getBold(14f);
    private final Font fontInput = getRegular(14f);
    private final Font fontButton = getBold(14f);
    private final Font fontMetric = getBold(26f);
    private final Font fontTable = getRegular(14f);
    private final Font fontTableBold = getBold(14f);

    // Form input components (Expenses Entry Form)
    private JTextField titleField;
    private JComboBox<String> categoryCombo;
    private JTextField amountField;
    private JTextField dateField;
    private JTextArea notesArea;

    // Overview metric labels
    private JLabel totalExpenseLabel;
    private JLabel budgetDisplayLabel;
    private JLabel remainingLabel;
    private JTextField budgetInputField;
    private JProgressBar budgetProgressBar;
    private JLabel progressCaptionLabel;

    // Table and search components (Records Section)
    private JTable expenseTable;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterCategoryCombo;
    private JTextField searchField;
    private JLabel tableCountLabel;

    // Constructs the frame, loads data manager, and builds views
    public MainFrame() {
        super("Personal Expense Tracker");
        this.manager = new ExpenseManager();
        initUI();
        refreshAllViews();
    }

    // Builds the primary window layout, header, and tabbed sections
    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 780);
        setMinimumSize(new Dimension(960, 660));
        setLocationRelativeTo(null);

        JPanel rootPanel = new JPanel(new BorderLayout(0, 0));
        rootPanel.setBackground(BG_CANVAS);

        // Header
        rootPanel.add(createTopBar(), BorderLayout.NORTH);

        // Tab Navigation Container
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(getBold(14f));
        tabs.setBackground(BG_CANVAS);
        tabs.setForeground(TEXT_MAIN);
        tabs.setFocusable(false);

        // Functional views
        tabs.addTab("Dashboard & Overview", createOverviewPanel());
        tabs.addTab("Expenses Entry Form", createManagePanel());
        tabs.addTab("Expense Records & History", createRecordsPanel());

        rootPanel.add(tabs, BorderLayout.CENTER);
        setContentPane(rootPanel);
    }

    // Creates the top application bar with clean branding
    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(18, 28, 18, 28)
        ));

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setBackground(CARD_BG);

        JLabel brand = new JLabel("Personal Expense Tracker");
        brand.setFont(fontTitle);
        brand.setForeground(TEXT_MAIN);

        JLabel meta = new JLabel("Track spending, manage budgets, and review expense history");
        meta.setFont(fontSubtitle);
        meta.setForeground(TEXT_MUTED);

        titleBlock.add(brand);
        titleBlock.add(meta);

        bar.add(titleBlock, BorderLayout.WEST);
        return bar;
    }

    // Builds the dashboard showing summary cards and budget progress
    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 24));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        // 3 KPI metric summary cards
        JPanel metricsGrid = new JPanel(new GridLayout(1, 3, 20, 0));
        metricsGrid.setOpaque(false);

        budgetDisplayLabel = new JLabel("PHP 0.00", SwingConstants.LEFT);
        totalExpenseLabel = new JLabel("PHP 0.00", SwingConstants.LEFT);
        remainingLabel = new JLabel("PHP 0.00", SwingConstants.LEFT);

        metricsGrid.add(createMetricCard("Allocated Budget", budgetDisplayLabel, "Configured spending limit"));
        metricsGrid.add(createMetricCard("Total Expenses", totalExpenseLabel, "Cumulative recorded costs"));
        metricsGrid.add(createMetricCard("Remaining Balance", remainingLabel, "Available budget remainder"));

        // Progress bar container
        JPanel centerCard = new JPanel();
        centerCard.setLayout(new BoxLayout(centerCard, BoxLayout.Y_AXIS));
        centerCard.setBackground(CARD_BG);
        centerCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(24, 24, 24, 24)
        ));

        JLabel progressTitle = new JLabel("Budget Utilization Status");
        progressTitle.setFont(fontHeader);
        progressTitle.setForeground(TEXT_MAIN);
        progressTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        progressCaptionLabel = new JLabel("Current spending percentage");
        progressCaptionLabel.setFont(fontSubtitle);
        progressCaptionLabel.setForeground(TEXT_MUTED);
        progressCaptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        budgetProgressBar = new JProgressBar(0, 100);
        budgetProgressBar.setPreferredSize(new Dimension(800, 20));
        budgetProgressBar.setMaximumSize(new Dimension(Short.MAX_VALUE, 20));
        budgetProgressBar.setStringPainted(true);
        budgetProgressBar.setFont(getBold(13f));
        budgetProgressBar.setBackground(new Color(226, 232, 240));
        budgetProgressBar.setForeground(PRIMARY_BTN);
        budgetProgressBar.setBorder(new LineBorder(BORDER_COLOR, 1));
        budgetProgressBar.setUI(new BasicProgressBarUI());
        budgetProgressBar.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Budget update controls
        JPanel budgetRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        budgetRow.setOpaque(false);
        budgetRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel budgetLbl = new JLabel("Set Monthly Budget (PHP):");
        budgetLbl.setFont(fontLabel);
        budgetLbl.setForeground(TEXT_MAIN);

        budgetInputField = createStyledTextField(14);
        JButton updateBudgetBtn = createStyledButton("Save Budget Limit", PRIMARY_BTN, Color.WHITE);
        updateBudgetBtn.addActionListener(e -> handleUpdateBudget());

        budgetRow.add(budgetLbl);
        budgetRow.add(budgetInputField);
        budgetRow.add(updateBudgetBtn);

        centerCard.add(progressTitle);
        centerCard.add(Box.createRigidArea(new Dimension(0, 6)));
        centerCard.add(progressCaptionLabel);
        centerCard.add(Box.createRigidArea(new Dimension(0, 18)));
        centerCard.add(budgetProgressBar);
        centerCard.add(Box.createRigidArea(new Dimension(0, 28)));
        centerCard.add(budgetRow);

        panel.add(metricsGrid, BorderLayout.NORTH);
        panel.add(centerCard, BorderLayout.CENTER);

        return panel;
    }

    // Helper factory method creating reusable metric card panels
    private JPanel createMetricCard(String title, JLabel valueLabel, String subtext) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(22, 24, 22, 24)
        ));

        JLabel titleLbl = new JLabel(title.toUpperCase());
        titleLbl.setFont(getBold(13f));
        titleLbl.setForeground(TEXT_MUTED);

        valueLabel.setFont(fontMetric);
        valueLabel.setForeground(TEXT_MAIN);

        JLabel subLbl = new JLabel(subtext);
        subLbl.setFont(getRegular(13f));
        subLbl.setForeground(TEXT_MUTED);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(subLbl, BorderLayout.SOUTH);
        return card;
    }

    // Expenses Entry Form: Contains only Add Expense and Clear Form buttons
    private JPanel createManagePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel formCard = new JPanel(new BorderLayout(0, 20));
        formCard.setBackground(CARD_BG);
        formCard.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(26, 26, 26, 26)
        ));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBox.setOpaque(false);
        JLabel formHeading = new JLabel("Expenses Entry Form");
        formHeading.setFont(fontHeader);
        formHeading.setForeground(TEXT_MAIN);

        JLabel formSub = new JLabel("Fill in the fields below to record a new expense item.");
        formSub.setFont(fontSubtitle);
        formSub.setForeground(TEXT_MUTED);

        titleBox.add(formHeading);
        titleBox.add(formSub);
        formCard.add(titleBox, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridBagLayout());
        grid.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        titleField = createStyledTextField(25);
        String[] categories = {"Food & Dining", "Transportation", "Utilities", "Education", "Entertainment", "Health", "Shopping", "Others"};
        categoryCombo = new JComboBox<>(categories);
        categoryCombo.setFont(fontInput);
        categoryCombo.setBackground(CARD_BG);
        categoryCombo.setForeground(TEXT_MAIN);
        categoryCombo.setPreferredSize(new Dimension(200, 38));

        amountField = createStyledTextField(25);
        dateField = createStyledTextField(25);
        dateField.setText(LocalDate.now().toString());

        notesArea = new JTextArea(4, 25);
        notesArea.setFont(fontInput);
        notesArea.setForeground(TEXT_MAIN);
        notesArea.setLineWrap(true);
        notesArea.setWrapStyleWord(true);
        notesArea.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setBorder(new LineBorder(BORDER_COLOR, 1));

        int row = 0;
        addFormItem(grid, gbc, row++, "Description / Title *", titleField);
        addFormItem(grid, gbc, row++, "Category *", categoryCombo);
        addFormItem(grid, gbc, row++, "Amount (PHP) *", amountField);
        addFormItem(grid, gbc, row++, "Date (YYYY-MM-DD) *", dateField);
        addFormItem(grid, gbc, row++, "Notes", notesScroll);

        formCard.add(grid, BorderLayout.CENTER);

        // Actions: strictly Add Expense and Clear Form
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        actions.setOpaque(false);

        JButton addBtn = createStyledButton("Add Expense", PRIMARY_BTN, Color.WHITE);
        addBtn.addActionListener(e -> handleAddExpense());

        JButton clearBtn = createStyledButton("Clear Form", new Color(226, 232, 240), TEXT_MAIN);
        clearBtn.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(10, 18, 10, 18)));
        clearBtn.addActionListener(e -> clearForm());

        actions.add(addBtn);
        actions.add(clearBtn);

        formCard.add(actions, BorderLayout.SOUTH);
        panel.add(formCard, BorderLayout.NORTH);

        return panel;
    }

    // Helper to add labeled rows into the GridBagLayout form
    private void addFormItem(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.22;
        JLabel lbl = new JLabel(label);
        lbl.setFont(fontLabel);
        lbl.setForeground(TEXT_MAIN);
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.78;
        panel.add(comp, gbc);
    }

    // Expense Records & History: Houses Table, Search, and Update & Delete actions
    private JPanel createRecordsPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 18));
        panel.setBackground(BG_CANVAS);
        panel.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Filter and Search Toolbar
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(CARD_BG);
        bar.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(14, 18, 14, 18)
        ));

        JPanel leftControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftControls.setOpaque(false);

        JLabel filterLbl = new JLabel("Category:");
        filterLbl.setFont(fontLabel);
        filterLbl.setForeground(TEXT_MAIN);

        String[] filterOptions = {"All", "Food & Dining", "Transportation", "Utilities", "Education", "Entertainment", "Health", "Shopping", "Others"};
        filterCategoryCombo = new JComboBox<>(filterOptions);
        filterCategoryCombo.setFont(fontInput);
        filterCategoryCombo.setBackground(CARD_BG);
        filterCategoryCombo.setForeground(TEXT_MAIN);
        filterCategoryCombo.setPreferredSize(new Dimension(180, 36));
        filterCategoryCombo.addActionListener(e -> applyFilter());

        JLabel searchLbl = new JLabel("Search:");
        searchLbl.setFont(fontLabel);
        searchLbl.setForeground(TEXT_MAIN);

        searchField = createStyledTextField(15);
        searchField.setPreferredSize(new Dimension(200, 36));

        JButton searchBtn = createStyledButton("Search", PRIMARY_BTN, Color.WHITE);
        searchBtn.addActionListener(e -> applyFilter());

        JButton resetBtn = createStyledButton("Reset", new Color(226, 232, 240), TEXT_MAIN);
        resetBtn.setBorder(new CompoundBorder(new LineBorder(BORDER_COLOR, 1), new EmptyBorder(8, 14, 8, 14)));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            filterCategoryCombo.setSelectedIndex(0);
            applyFilter();
        });

        leftControls.add(filterLbl);
        leftControls.add(filterCategoryCombo);
        leftControls.add(Box.createRigidArea(new Dimension(8, 0)));
        leftControls.add(searchLbl);
        leftControls.add(searchField);
        leftControls.add(searchBtn);
        leftControls.add(resetBtn);

        tableCountLabel = new JLabel("0 records found");
        tableCountLabel.setFont(getBold(14f));
        tableCountLabel.setForeground(TEXT_MUTED);

        bar.add(leftControls, BorderLayout.WEST);
        bar.add(tableCountLabel, BorderLayout.EAST);

        // Records Table
        String[] columnNames = {"ID", "Description", "Category", "Amount (PHP)", "Date", "Notes"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        expenseTable = new JTable(tableModel);
        expenseTable.setFont(fontTable);
        expenseTable.setForeground(TEXT_MAIN);
        expenseTable.setRowHeight(38);
        expenseTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        expenseTable.setShowGrid(true);
        expenseTable.setGridColor(BORDER_COLOR);
        expenseTable.setSelectionBackground(ROW_SELECTED);
        expenseTable.setSelectionForeground(TEXT_MAIN);

        JTableHeader header = expenseTable.getTableHeader();
        header.setFont(getBold(14f));
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_MAIN);
        header.setPreferredSize(new Dimension(0, 40));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_COLOR));

        // Custom cell renderer: polymorphism in Swing table rendering
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                setBorder(new EmptyBorder(0, 12, 0, 12));
                if (isSelected) {
                    c.setBackground(ROW_SELECTED);
                    c.setForeground(TEXT_MAIN);
                } else {
                    c.setBackground(row % 2 == 0 ? CARD_BG : new Color(248, 250, 252));
                    c.setForeground(TEXT_MAIN);
                }
                if (col == 3) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                    setFont(fontTableBold);
                } else if (col == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(fontTableBold);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                    setFont(fontTable);
                }
                return c;
            }
        };

        for (int i = 0; i < expenseTable.getColumnCount(); i++) {
            expenseTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        expenseTable.getColumnModel().getColumn(0).setPreferredWidth(60);
        expenseTable.getColumnModel().getColumn(1).setPreferredWidth(230);
        expenseTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        expenseTable.getColumnModel().getColumn(3).setPreferredWidth(140);
        expenseTable.getColumnModel().getColumn(4).setPreferredWidth(120);
        expenseTable.getColumnModel().getColumn(5).setPreferredWidth(280);

        JScrollPane tableScroll = new JScrollPane(expenseTable);
        tableScroll.setBorder(new LineBorder(BORDER_COLOR, 1));
        tableScroll.getViewport().setBackground(CARD_BG);

        // Bottom Action Bar: Update Record & Delete Record
        JPanel bottomRecordActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        bottomRecordActions.setBackground(CARD_BG);
        bottomRecordActions.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 14, 8, 14)
        ));

        JButton updateBtn = createStyledButton("Update Record", new Color(51, 65, 85), Color.WHITE);
        updateBtn.addActionListener(e -> handleUpdateExpenseInRecords());

        JButton deleteBtn = createStyledButton("Delete Record", DANGER_BTN, Color.WHITE);
        deleteBtn.addActionListener(e -> handleDeleteExpenseInRecords());

        JLabel tipLbl = new JLabel("Select a record row in the table above, then click Update or Delete.");
        tipLbl.setFont(getRegular(13f));
        tipLbl.setForeground(TEXT_MUTED);

        bottomRecordActions.add(updateBtn);
        bottomRecordActions.add(deleteBtn);
        bottomRecordActions.add(Box.createRigidArea(new Dimension(10, 0)));
        bottomRecordActions.add(tipLbl);

        panel.add(bar, BorderLayout.NORTH);
        panel.add(tableScroll, BorderLayout.CENTER);
        panel.add(bottomRecordActions, BorderLayout.SOUTH);

        return panel;
    }

    // Creates consistent input text fields
    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(fontInput);
        field.setForeground(TEXT_MAIN);
        field.setCaretColor(TEXT_MAIN);
        field.setBackground(CARD_BG);
        field.setBorder(new CompoundBorder(
                new LineBorder(BORDER_COLOR, 1),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 38));
        return field;
    }

    // Creates styled button components
    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setFont(fontButton);
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setOpaque(true);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(10, 18, 10, 18));
        return btn;
    }

    // Validates inputs and delegates expense addition to ExpenseManager
    private void handleAddExpense() {
        String title = titleField.getText().trim();
        String category = (String) categoryCombo.getSelectedItem();
        String amountStr = amountField.getText().trim();
        String dateStr = dateField.getText().trim();
        String notes = notesArea.getText().trim();

        // Title validation
        if (title.isEmpty()) {
            showNotice("Expense description cannot be empty.", JOptionPane.WARNING_MESSAGE);
            titleField.requestFocus();
            return;
        }

        // Amount validation
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                showNotice("Amount must be greater than zero.", JOptionPane.WARNING_MESSAGE);
                amountField.requestFocus();
                return;
            }
        } catch (NumberFormatException e) {
            showNotice("Please enter a valid numeric amount.", JOptionPane.WARNING_MESSAGE);
            amountField.requestFocus();
            return;
        }

        // Date validation
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr);
        } catch (DateTimeParseException e) {
            showNotice("Invalid date format. Use YYYY-MM-DD.", JOptionPane.WARNING_MESSAGE);
            dateField.requestFocus();
            return;
        }

        // Delegate persistence to controller
        manager.addExpense(title, category, amount, date, notes);
        showNotice("Expense record added successfully.", JOptionPane.INFORMATION_MESSAGE);
        clearForm();
        refreshAllViews();
    }

    // Updates an existing record selected from the records table
    private void handleUpdateExpenseInRecords() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            showNotice("Please select a record from the table to update.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String currentTitle = tableModel.getValueAt(selectedRow, 1).toString();
        String currentCategory = tableModel.getValueAt(selectedRow, 2).toString();
        String currentAmount = tableModel.getValueAt(selectedRow, 3).toString().replace(",", "");
        String currentDate = tableModel.getValueAt(selectedRow, 4).toString();
        String currentNotes = tableModel.getValueAt(selectedRow, 5).toString();

        // Modal Update Dialog for clean user experience
        JPanel editPanel = new JPanel(new GridLayout(5, 2, 8, 10));
        JTextField editTitleField = new JTextField(currentTitle);
        String[] categories = {"Food & Dining", "Transportation", "Utilities", "Education", "Entertainment", "Health", "Shopping", "Others"};
        JComboBox<String> editCategoryCombo = new JComboBox<>(categories);
        editCategoryCombo.setSelectedItem(currentCategory);
        JTextField editAmountField = new JTextField(currentAmount);
        JTextField editDateField = new JTextField(currentDate);
        JTextField editNotesField = new JTextField(currentNotes);

        editPanel.add(new JLabel("Description * :"));
        editPanel.add(editTitleField);
        editPanel.add(new JLabel("Category * :"));
        editPanel.add(editCategoryCombo);
        editPanel.add(new JLabel("Amount (PHP) * :"));
        editPanel.add(editAmountField);
        editPanel.add(new JLabel("Date (YYYY-MM-DD) * :"));
        editPanel.add(editDateField);
        editPanel.add(new JLabel("Notes :"));
        editPanel.add(editNotesField);

        int result = JOptionPane.showConfirmDialog(this, editPanel, "Update Record #" + id, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result == JOptionPane.OK_OPTION) {
            String newTitle = editTitleField.getText().trim();
            String newCategory = (String) editCategoryCombo.getSelectedItem();
            String newAmountStr = editAmountField.getText().trim();
            String newDateStr = editDateField.getText().trim();
            String newNotes = editNotesField.getText().trim();

            if (newTitle.isEmpty()) {
                showNotice("Description cannot be empty.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double newAmount;
            try {
                newAmount = Double.parseDouble(newAmountStr);
                if (newAmount <= 0) {
                    showNotice("Amount must be greater than zero.", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException e) {
                showNotice("Invalid numeric amount.", JOptionPane.WARNING_MESSAGE);
                return;
            }

            LocalDate newDate;
            try {
                newDate = LocalDate.parse(newDateStr);
            } catch (DateTimeParseException e) {
                showNotice("Invalid date format (YYYY-MM-DD).", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Perform update via manager
            if (manager.updateExpense(id, newTitle, newCategory, newAmount, newDate, newNotes)) {
                showNotice("Record #" + id + " updated successfully.", JOptionPane.INFORMATION_MESSAGE);
                refreshAllViews();
            }
        }
    }

    // Deletes selected record from the records table
    private void handleDeleteExpenseInRecords() {
        int selectedRow = expenseTable.getSelectedRow();
        if (selectedRow == -1) {
            showNotice("Please select a record from the table to delete.", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int id = Integer.parseInt(tableModel.getValueAt(selectedRow, 0).toString());
        String title = tableModel.getValueAt(selectedRow, 1).toString();

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete record #" + id + " (" + title + ")?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            if (manager.deleteExpense(id)) {
                showNotice("Record #" + id + " deleted successfully.", JOptionPane.INFORMATION_MESSAGE);
                refreshAllViews();
            }
        }
    }

    // Handles user budget adjustment and saves new threshold
    private void handleUpdateBudget() {
        String raw = budgetInputField.getText().trim();
        try {
            double newBudget = Double.parseDouble(raw);
            if (newBudget < 0) {
                showNotice("Budget cannot be negative.", JOptionPane.WARNING_MESSAGE);
                return;
            }
            manager.setMonthlyBudget(newBudget);
            budgetInputField.setText("");
            refreshAllViews();
            showNotice("Monthly budget updated to PHP " + String.format("%,.2f", newBudget), JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showNotice("Please enter a valid numeric value.", JOptionPane.WARNING_MESSAGE);
        }
    }

    // Resets entry form fields to initial blank state
    private void clearForm() {
        titleField.setText("");
        categoryCombo.setSelectedIndex(0);
        amountField.setText("");
        dateField.setText(LocalDate.now().toString());
        notesArea.setText("");
    }

    // Filters and populates table rows according to category and search terms
    private void applyFilter() {
        String selectedCategory = (String) filterCategoryCombo.getSelectedItem();
        String query = searchField.getText().trim().toLowerCase();

        tableModel.setRowCount(0);
        List<Expense> expenses = manager.getAllExpenses();
        int count = 0;

        for (Expense exp : expenses) {
            boolean categoryMatch = "All".equalsIgnoreCase(selectedCategory) || exp.getCategory().equalsIgnoreCase(selectedCategory);
            boolean queryMatch = query.isEmpty() ||
                    exp.getTitle().toLowerCase().contains(query) ||
                    exp.getNotes().toLowerCase().contains(query) ||
                    String.valueOf(exp.getId()).equals(query);

            if (categoryMatch && queryMatch) {
                count++;
                tableModel.addRow(new Object[]{
                        exp.getId(),
                        exp.getTitle(),
                        exp.getCategory(),
                        String.format("%,.2f", exp.getAmount()),
                        exp.getDate().toString(),
                        exp.getNotes()
                });
            }
        }
        if (tableCountLabel != null) {
            tableCountLabel.setText(count + " records found");
        }
    }

    // Synchronizes all UI components with the underlying ExpenseManager state
    private void refreshAllViews() {
        applyFilter();

        double total = manager.getTotalExpenses();
        double budget = manager.getMonthlyBudget();
        double remaining = manager.getRemainingBudget();

        budgetDisplayLabel.setText(String.format("PHP %,.2f", budget));
        totalExpenseLabel.setText(String.format("PHP %,.2f", total));
        remainingLabel.setText(String.format("PHP %,.2f", remaining));

        if (remaining < 0) {
            remainingLabel.setForeground(DANGER_BTN);
        } else {
            remainingLabel.setForeground(SUCCESS_COLOR);
        }

        int percentage = 0;
        if (budget > 0) {
            percentage = (int) Math.min(100, Math.round((total / budget) * 100));
        }
        budgetProgressBar.setValue(percentage);

        if (percentage >= 100) {
            budgetProgressBar.setForeground(DANGER_BTN);
            progressCaptionLabel.setText(percentage + "% spent — Budget limit reached");
        } else if (percentage >= 80) {
            budgetProgressBar.setForeground(new Color(217, 119, 6)); // Amber
            progressCaptionLabel.setText(percentage + "% spent — Approaching budget threshold");
        } else {
            budgetProgressBar.setForeground(PRIMARY_BTN);
            progressCaptionLabel.setText(percentage + "% spent of total budget allowance");
        }
    }

    // Dialog helper for uniform notification popups
    private void showNotice(String message, int messageType) {
        JOptionPane.showMessageDialog(this, message, "Notice", messageType);
    }
}
