import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.List;

// --- LOGIC CLASSES (Kept same as your original code) ---

enum TransactionType { INCOME, EXPENSE }

class Transaction implements Serializable {
    private static final long serialVersionUID = 1L;
    private String id;
    private TransactionType type;
    private String category;
    private double amount;
    private LocalDate date;
    private String description;

    public Transaction(String id, TransactionType type, String category, double amount, LocalDate date, String description) {
        this.id = id;
        this.type = type;
        this.category = category;
        this.amount = amount;
        this.date = date;
        this.description = description;
    }

    public String getId() { return id; }
    public TransactionType getType() { return type; }
    public String getCategory() { return category; }
    public double getAmount() { return amount; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
}

class Category {
    public static final String[] INCOME_CATEGORIES = { "Salary", "Freelance", "Business", "Investment", "Gift", "Bonus", "Other" };
    public static final String[] EXPENSE_CATEGORIES = { "Food & Dining", "Transportation", "Shopping", "Bills", "Entertainment", "Health", "Education", "Travel", "Rent", "Groceries", "Other" };

    public static String[] getCategories(TransactionType type) {
        return type == TransactionType.INCOME ? INCOME_CATEGORIES : EXPENSE_CATEGORIES;
    }
}

class DataManager {
    private static final String DATA_FILE = "cashdash_data.dat";
    public static void saveTransactions(List<Transaction> transactions) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(transactions);
        } catch (IOException e) { e.printStackTrace(); }
    }
    @SuppressWarnings("unchecked")
    public static List<Transaction> loadTransactions() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(DATA_FILE))) {
            return (List<Transaction>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) { return new ArrayList<>(); }
    }
}

class FinanceCalculator {
    public static double calculateTotalIncome(List<Transaction> transactions) {
        return transactions.stream().filter(t -> t.getType() == TransactionType.INCOME).mapToDouble(Transaction::getAmount).sum();
    }
    public static double calculateTotalExpense(List<Transaction> transactions) {
        return transactions.stream().filter(t -> t.getType() == TransactionType.EXPENSE).mapToDouble(Transaction::getAmount).sum();
    }
    public static Map<String, Double> getCategoryWiseExpenses(List<Transaction> transactions) {
        Map<String, Double> categoryMap = new HashMap<>();
        transactions.stream().filter(t -> t.getType() == TransactionType.EXPENSE).forEach(t -> categoryMap.merge(t.getCategory(), t.getAmount(), Double::sum));
        return categoryMap;
    }
}

// --- MODERN UI COMPONENTS ---

// 1. Custom Button with Rounded Corners and Hover Effect
class ModernButton extends JButton {
    private Color normalColor;
    private Color hoverColor;

    public ModernButton(String text, Color color) {
        super(text);
        this.normalColor = color;
        this.hoverColor = color.darker();
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setOpaque(false);
        setForeground(Color.WHITE);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
        setCursor(new Cursor(Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { setBackground(hoverColor); repaint(); }
            public void mouseExited(MouseEvent e) { setBackground(normalColor); repaint(); }
        });
        setBackground(normalColor);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 15, 15)); // 15px radius
        g2.setColor(getForeground());
        FontMetrics fm = g2.getFontMetrics();
        int x = (getWidth() - fm.stringWidth(getText())) / 2;
        int y = (getHeight() + fm.getAscent()) / 2 - 2;
        g2.drawString(getText(), x, y);
        g2.dispose();
    }
}

// --- MAIN APPLICATION ---

public class CashDash extends JFrame {

    // Modern Color Palette
    private static final Color PRIMARY_COLOR = new Color(55, 65, 81); // Dark Gray/Blue
    private static final Color ACCENT_COLOR = new Color(79, 70, 229); // Indigo
    private static final Color BG_COLOR = new Color(243, 244, 246); // Light Gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color INCOME_COLOR = new Color(16, 185, 129); // Emerald
    private static final Color EXPENSE_COLOR = new Color(239, 68, 68); // Red

    private List<Transaction> transactions;
    private DefaultTableModel tableModel;
    private JTable transactionTable;
    private JLabel incomeLabel, expenseLabel, balanceLabel;
    private JComboBox<String> filterMonthCombo, filterYearCombo;

    public CashDash() {
        transactions = DataManager.loadTransactions();
        initializeUI();
        refreshData();
    }

    private void initializeUI() {
        setTitle("CashDash");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BG_COLOR);

        // Header
        add(createHeaderPanel(), BorderLayout.NORTH);

        // Main Content (Dashboard + Table)
        JPanel mainContainer = new JPanel(new BorderLayout(20, 20));
        mainContainer.setBackground(BG_COLOR);
        mainContainer.setBorder(new EmptyBorder(20, 20, 20, 20));

        mainContainer.add(createDashboardPanel(), BorderLayout.NORTH);
        mainContainer.add(createTablePanel(), BorderLayout.CENTER);

        add(mainContainer, BorderLayout.CENTER);

        // Actions (Bottom)
        add(createActionPanel(), BorderLayout.SOUTH);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(CARD_BG);
        panel.setPreferredSize(new Dimension(getWidth(), 80));
        panel.setBorder(new MatteBorder(0, 0, 1, 0, new Color(229, 231, 235))); // Bottom border only

        JPanel textPanel = new JPanel(new GridLayout(2, 1));
        textPanel.setOpaque(false);
        textPanel.setBorder(new EmptyBorder(15, 25, 15, 25));

        JLabel titleLabel = new JLabel("CashDash");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        titleLabel.setForeground(PRIMARY_COLOR);

        JLabel subtitleLabel = new JLabel("Financial Overview");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(Color.GRAY);

        textPanel.add(titleLabel);
        textPanel.add(subtitleLabel);
        panel.add(textPanel, BorderLayout.WEST);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 3, 20, 0));
        panel.setBackground(BG_COLOR);

        incomeLabel = createStatCard("Total Income", "Rs.0.00", INCOME_COLOR);
        expenseLabel = createStatCard("Total Expense", "Rs.0.00", EXPENSE_COLOR);
        balanceLabel = createStatCard("Available Balance", "Rs.0.00", ACCENT_COLOR);

        panel.add(incomeLabel);
        panel.add(expenseLabel);
        panel.add(balanceLabel);

        return panel;
    }

    private JLabel createStatCard(String title, String value, Color valueColor) {
        JPanel card = new JPanel(new GridLayout(2, 1));
        card.setBackground(CARD_BG);
        // Modern shadow simulation using compound border
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(229, 231, 235), 1),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JLabel tLabel = new JLabel(title);
        tLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tLabel.setForeground(Color.GRAY);

        JLabel vLabel = new JLabel(value);
        vLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        vLabel.setForeground(valueColor);

        card.add(tLabel);
        card.add(vLabel);

        // Wrapper to handle layout nicely
        JLabel wrapper = new JLabel();
        wrapper.setLayout(new BorderLayout());
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(BG_COLOR);

        // Filter Bar
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        filterPanel.setBackground(CARD_BG);
        filterPanel.setBorder(new LineBorder(new Color(229, 231, 235), 1));

        JLabel filterLbl = new JLabel("Filter History:");
        filterLbl.setFont(new Font("Segoe UI", Font.BOLD, 14));

        String[] months = {"All Months", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December"};
        filterMonthCombo = new JComboBox<>(months);
        filterMonthCombo.setBackground(Color.WHITE);

        String[] years = {"All Years", "2024", "2025", "2026"};
        filterYearCombo = new JComboBox<>(years);
        filterYearCombo.setBackground(Color.WHITE);

        ModernButton applyBtn = new ModernButton("Apply", ACCENT_COLOR);
        applyBtn.setPreferredSize(new Dimension(100, 30));
        applyBtn.addActionListener(e -> applyFilter());

        ModernButton resetBtn = new ModernButton("Reset", Color.GRAY);
        resetBtn.setPreferredSize(new Dimension(80, 30));
        resetBtn.addActionListener(e -> resetFilter());

        filterPanel.add(filterLbl);
        filterPanel.add(filterMonthCombo);
        filterPanel.add(filterYearCombo);
        filterPanel.add(applyBtn);
        filterPanel.add(resetBtn);

        panel.add(filterPanel, BorderLayout.NORTH);

        // Table styling
        String[] columns = {"ID", "Type", "Category", "Amount", "Date", "Description"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(40); // Taller rows for modern look
        transactionTable.setShowVerticalLines(false);
        transactionTable.setGridColor(new Color(229, 231, 235));
        transactionTable.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        transactionTable.setSelectionBackground(new Color(238, 242, 255));
        transactionTable.setSelectionForeground(PRIMARY_COLOR);

        // Header styling
        JTableHeader header = transactionTable.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 14));
        header.setBackground(Color.WHITE);
        header.setForeground(PRIMARY_COLOR);
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, new Color(229, 231, 235)));
        ((DefaultTableCellRenderer)header.getDefaultRenderer()).setHorizontalAlignment(JLabel.LEFT);

        JScrollPane scrollPane = new JScrollPane(transactionTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.getViewport().setBackground(Color.WHITE);

        panel.add(scrollPane, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createActionPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        panel.setBackground(BG_COLOR);

        ModernButton btnIncome = new ModernButton("+ Income", INCOME_COLOR);
        btnIncome.setPreferredSize(new Dimension(140, 45));
        btnIncome.addActionListener(e -> showAddTransactionDialog(TransactionType.INCOME));

        ModernButton btnExpense = new ModernButton("- Expense", EXPENSE_COLOR);
        btnExpense.setPreferredSize(new Dimension(140, 45));
        btnExpense.addActionListener(e -> showAddTransactionDialog(TransactionType.EXPENSE));

        ModernButton btnReport = new ModernButton("View Report", ACCENT_COLOR);
        btnReport.setPreferredSize(new Dimension(140, 45));
        btnReport.addActionListener(e -> showCategoryReport());

        ModernButton btnDelete = new ModernButton("Delete", new Color(156, 163, 175));
        btnDelete.setPreferredSize(new Dimension(120, 45));
        btnDelete.addActionListener(e -> deleteTransaction());

        panel.add(btnIncome);
        panel.add(btnExpense);
        panel.add(btnReport);
        panel.add(btnDelete);

        return panel;
    }

    // --- Helper Methods (Dialogs & Logic) ---
    // Note: Kept strictly functional, logic is identical to your original code

    private void showAddTransactionDialog(TransactionType type) {
        JDialog dialog = new JDialog(this, "Add " + type, true);
        dialog.setLayout(new GridLayout(6, 2, 15, 15));
        dialog.setSize(400, 380);
        ((JPanel)dialog.getContentPane()).setBorder(new EmptyBorder(20, 20, 20, 20));

        JComboBox<String> categoryCombo = new JComboBox<>(Category.getCategories(type));
        categoryCombo.setBackground(Color.WHITE);
        JTextField amountField = new JTextField();
        JTextField dateField = new JTextField(LocalDate.now().toString());
        JTextField descField = new JTextField();

        dialog.add(new JLabel("Category:")); dialog.add(categoryCombo);
        dialog.add(new JLabel("Amount (Rs):")); dialog.add(amountField);
        dialog.add(new JLabel("Date:")); dialog.add(dateField);
        dialog.add(new JLabel("Description:")); dialog.add(descField);

        JButton saveBtn = new JButton("Save");
        saveBtn.setBackground(type == TransactionType.INCOME ? INCOME_COLOR : EXPENSE_COLOR);
        saveBtn.setForeground(Color.WHITE);

        saveBtn.addActionListener(e -> {
            try {
                String cat = (String) categoryCombo.getSelectedItem();
                double amt = Double.parseDouble(amountField.getText());
                LocalDate dt = LocalDate.parse(dateField.getText());
                String desc = descField.getText();
                if (amt <= 0) throw new Exception();

                transactions.add(new Transaction("TXN" + System.currentTimeMillis(), type, cat, amt, dt, desc));
                DataManager.saveTransactions(transactions);
                refreshData();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Invalid Input");
            }
        });

        dialog.add(new JLabel(""));
        dialog.add(saveBtn);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void deleteTransaction() {
        int row = transactionTable.getSelectedRow();
        if (row == -1) return;
        if(JOptionPane.showConfirmDialog(this, "Delete selected?", "Confirm", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            String id = (String) tableModel.getValueAt(row, 0);
            transactions.removeIf(t -> t.getId().equals(id));
            DataManager.saveTransactions(transactions);
            refreshData();
        }
    }

    private void showCategoryReport() {
        Map<String, Double> data = FinanceCalculator.getCategoryWiseExpenses(transactions);
        StringBuilder sb = new StringBuilder("Expenses by Category:\n\n");
        data.forEach((k, v) -> sb.append(k).append(": Rs.").append(v).append("\n"));
        JOptionPane.showMessageDialog(this, new JTextArea(sb.toString()));
    }

    private void applyFilter() {
        // Simple logic for filtering
        String m = (String) filterMonthCombo.getSelectedItem();
        String y = (String) filterYearCombo.getSelectedItem();
        List<Transaction> filtered = new ArrayList<>();

        for(Transaction t : transactions) {
            boolean mMatch = m.startsWith("All") || t.getDate().getMonth().name().equalsIgnoreCase(m);
            boolean yMatch = y.startsWith("All") || String.valueOf(t.getDate().getYear()).equals(y);
            if(mMatch && yMatch) filtered.add(t);
        }
        updateTable(filtered);
        updateDashboard(filtered);
    }

    private void resetFilter() {
        filterMonthCombo.setSelectedIndex(0);
        filterYearCombo.setSelectedIndex(0);
        refreshData();
    }

    private void refreshData() {
        updateTable(transactions);
        updateDashboard(transactions);
    }

    private void updateTable(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{t.getId(), t.getType(), t.getCategory(), String.format("Rs. %.2f", t.getAmount()), t.getDate(), t.getDescription()});
        }
    }

    private void updateDashboard(List<Transaction> list) {
        double in = FinanceCalculator.calculateTotalIncome(list);
        double ex = FinanceCalculator.calculateTotalExpense(list);

        // Update the value labels inside the wrapper/panel hierarchy
        setCardValue(incomeLabel, String.format("Rs. %.2f", in));
        setCardValue(expenseLabel, String.format("Rs. %.2f", ex));
        setCardValue(balanceLabel, String.format("Rs. %.2f", in - ex));
    }

    // Helper to drill down into the component hierarchy to find the Value label
    private void setCardValue(JLabel wrapper, String val) {
        JPanel card = (JPanel) wrapper.getComponent(0); // Get the card panel
        JLabel vLabel = (JLabel) card.getComponent(1); // Get the 2nd component (Value Label)
        vLabel.setText(val);
    }

    // Use the MatteBorder needed for header
    public static class MatteBorder extends javax.swing.border.MatteBorder {
        public MatteBorder(int top, int left, int bottom, int right, Color matteColor) {
            super(top, left, bottom, right, matteColor);
        }
    }

    public static void main(String[] args) {
        // Try to enable font anti-aliasing for the whole app
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");

        SwingUtilities.invokeLater(() -> new CashDash());
    }
}