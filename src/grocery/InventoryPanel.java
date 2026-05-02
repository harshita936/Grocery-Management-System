package grocery;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class InventoryPanel extends JPanel {

    private final DatabaseManager db;
    private final User currentUser;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private static final String[] COLUMNS = {"ID", "Name", "Category", "Price (₹)", "Qty", "Min Qty", "Status"};

    public InventoryPanel(DatabaseManager db, User currentUser) {
        this.db = db;
        this.currentUser = currentUser;
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        // ── Top bar ──────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setBackground(AppTheme.BG_MAIN);

        JLabel title = AppTheme.headerLabel("📦 Inventory Management");
        title.setFont(AppTheme.FONT_TITLE);

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setBackground(AppTheme.BG_MAIN);

        searchField = AppTheme.styledField(20);
        searchField.setToolTipText("Search by name or category");
        JButton searchBtn = AppTheme.primaryButton("Search");
        JButton clearBtn  = AppTheme.accentButton("Clear");

        searchBtn.addActionListener(e -> doSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); refresh(); });
        searchField.addActionListener(e -> doSearch());

        searchBar.add(new JLabel("Search:"));
        searchBar.add(searchField);
        searchBar.add(searchBtn);
        searchBar.add(clearBtn);

        topBar.add(title,     BorderLayout.WEST);
        topBar.add(searchBar, BorderLayout.EAST);

        // ── Table ─────────────────────────────────────
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel) {
            @Override public Component prepareRenderer(TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                if (!isRowSelected(row)) {
                    String status = (String) getValueAt(row, 6);
                    c.setBackground("⚠ Low Stock".equals(status) ? AppTheme.LOW_STOCK_ROW :
                                    row % 2 == 0 ? AppTheme.BG_CARD : AppTheme.TABLE_ALT);
                }
                return c;
            }
        };
        AppTheme.styleTable(table);

        // Column widths
        int[] widths = {50, 200, 120, 100, 70, 90, 100};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        // ── Action buttons ────────────────────────────
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setBackground(AppTheme.BG_MAIN);

        JButton addBtn    = AppTheme.primaryButton("+ Add Item");
        JButton editBtn   = AppTheme.accentButton("✏ Edit Item");
        JButton deleteBtn = AppTheme.dangerButton("🗑 Delete");
        JButton priceBtn  = AppTheme.primaryButton("💲 Change Price");

        addBtn.addActionListener(e  -> openItemDialog(null));
        editBtn.addActionListener(e -> {
            GroceryItem sel = getSelectedItem();
            if (sel != null) openItemDialog(sel);
            else showError("Please select an item to edit.");
        });
        deleteBtn.addActionListener(e -> deleteSelected());
        priceBtn.addActionListener(e -> changePrice());

        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(priceBtn);
        if (currentUser.isAdmin()) btnRow.add(deleteBtn);

        add(topBar,  BorderLayout.NORTH);
        add(scroll,  BorderLayout.CENTER);
        add(btnRow,  BorderLayout.SOUTH);

        refresh();
    }

    // ── Load data into table ──────────────────────
    public void refresh() {
        loadItems(db.getAllItems());
    }

    private void doSearch() {
        String q = searchField.getText().trim();
        if (q.isEmpty()) { refresh(); return; }
        loadItems(db.searchItems(q));
    }

    private void loadItems(List<GroceryItem> items) {
        tableModel.setRowCount(0);
        for (GroceryItem g : items) {
            tableModel.addRow(new Object[]{
                g.getId(), g.getName(), g.getCategory(),
                String.format("%.2f", g.getPrice()),
                g.getQuantity(), g.getLowStockThreshold(),
                g.isLowStock() ? "⚠ Low Stock" : "✅ OK"
            });
        }
    }

    // ── Get selected GroceryItem ──────────────────
    private GroceryItem getSelectedItem() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        int id = (int) tableModel.getValueAt(row, 0);
        return db.getAllItems().stream().filter(g -> g.getId() == id).findFirst().orElse(null);
    }

    // ── Add / Edit dialog ─────────────────────────
    private void openItemDialog(GroceryItem existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                                  isEdit ? "Edit Item" : "Add New Item", true);
        dlg.setSize(420, 400);
        dlg.setLocationRelativeTo(this);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField nameField     = AppTheme.styledField(15);
        JTextField categoryField = AppTheme.styledField(15);
        JTextField priceField    = AppTheme.styledField(15);
        JTextField qtyField      = AppTheme.styledField(15);
        JTextField minQtyField   = AppTheme.styledField(15);

        if (isEdit) {
            nameField.setText(existing.getName());
            categoryField.setText(existing.getCategory());
            priceField.setText(String.valueOf(existing.getPrice()));
            qtyField.setText(String.valueOf(existing.getQuantity()));
            minQtyField.setText(String.valueOf(existing.getLowStockThreshold()));
        }

        String[] labels = {"Item Name:", "Category:", "Price (₹):", "Quantity:", "Low Stock Threshold:"};
        JTextField[] fields = {nameField, categoryField, priceField, qtyField, minQtyField};

        for (int i = 0; i < labels.length; i++) {
            gc.gridx = 0; gc.gridy = i; gc.weightx = 0.3;
            panel.add(AppTheme.bodyLabel(labels[i]), gc);
            gc.gridx = 1; gc.weightx = 0.7;
            panel.add(fields[i], gc);
        }

        JButton saveBtn   = AppTheme.primaryButton(isEdit ? "Save Changes" : "Add Item");
        JButton cancelBtn = AppTheme.accentButton("Cancel");

        saveBtn.addActionListener(e -> {
            try {
                String name     = nameField.getText().trim();
                String category = categoryField.getText().trim();
                double price    = Double.parseDouble(priceField.getText().trim());
                int    qty      = Integer.parseInt(qtyField.getText().trim());
                int    minQty   = Integer.parseInt(minQtyField.getText().trim());

                if (name.isEmpty() || category.isEmpty()) { showError("Name and category cannot be empty."); return; }
                if (price <= 0)  { showError("Price must be positive."); return; }
                if (qty < 0)     { showError("Quantity cannot be negative."); return; }

                if (isEdit) {
                    existing.setName(name); existing.setCategory(category);
                    existing.setPrice(price); existing.setQuantity(qty);
                    existing.setLowStockThreshold(minQty);
                    db.updateItem(existing);
                } else {
                    db.addItem(new GroceryItem(db.getNextItemId(), name, category, price, qty, minQty));
                }
                dlg.dispose();
                refresh();
            } catch (NumberFormatException ex) {
                showError("Please enter valid numbers for price, quantity, and threshold.");
            }
        });

        cancelBtn.addActionListener(e -> dlg.dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gc.gridx = 0; gc.gridy = labels.length; gc.gridwidth = 2;
        gc.insets = new Insets(16, 6, 6, 6);
        panel.add(btnPanel, gc);

        dlg.setContentPane(panel);
        dlg.setVisible(true);
    }

    // ── Delete selected item ──────────────────────
    private void deleteSelected() {
        GroceryItem sel = getSelectedItem();
        if (sel == null) { showError("Please select an item to delete."); return; }
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete \"" + sel.getName() + "\"? This cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            db.deleteItem(sel.getId());
            refresh();
        }
    }

    // ── Change price dialog ───────────────────────
    private void changePrice() {
        GroceryItem sel = getSelectedItem();
        if (sel == null) { showError("Please select an item to change price."); return; }

        String input = JOptionPane.showInputDialog(this,
            "New price for \"" + sel.getName() + "\" (current: ₹" + sel.getPrice() + "):",
            "Change Price", JOptionPane.PLAIN_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            double newPrice = Double.parseDouble(input.trim());
            if (newPrice <= 0) { showError("Price must be positive."); return; }
            sel.setPrice(newPrice);
            db.updateItem(sel);
            refresh();
            JOptionPane.showMessageDialog(this, "Price updated to ₹" + newPrice, "Success", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException e) {
            showError("Please enter a valid number.");
        }
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
