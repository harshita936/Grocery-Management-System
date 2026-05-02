package grocery;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class CouponPanel extends JPanel {

    private final DatabaseManager db;
    private JTable table;
    private DefaultTableModel tableModel;

    public CouponPanel(DatabaseManager db) {
        this.db = db;
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = AppTheme.headerLabel("🏷️ Coupon & Discount Management");
        title.setFont(AppTheme.FONT_TITLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        // ── Coupon Table ──────────────────────────
        tableModel = new DefaultTableModel(new String[]{"Coupon Code", "Type", "Value", "Description"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        AppTheme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(130);
        table.getColumnModel().getColumn(1).setPreferredWidth(120);
        table.getColumnModel().getColumn(2).setPreferredWidth(80);
        table.getColumnModel().getColumn(3).setPreferredWidth(200);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));
        add(scroll, BorderLayout.CENTER);

        // ── Bottom panel ──────────────────────────
        JPanel bottom = new JPanel(new BorderLayout(16, 0));
        bottom.setBackground(AppTheme.BG_MAIN);

        // Add coupon form
        JPanel addCard = AppTheme.card();
        addCard.setLayout(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill   = GridBagConstraints.HORIZONTAL;

        JTextField codeField  = AppTheme.styledField(10);
        JTextField valueField = AppTheme.styledField(6);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Percentage (%) Off", "Flat (₹) Off"});
        typeCombo.setFont(AppTheme.FONT_BODY);

        gc.gridx = 0; gc.gridy = 0; addCard.add(AppTheme.bodyLabel("Code:"),    gc);
        gc.gridx = 1;               addCard.add(codeField,  gc);
        gc.gridx = 2;               addCard.add(AppTheme.bodyLabel("Value:"),   gc);
        gc.gridx = 3;               addCard.add(valueField, gc);
        gc.gridx = 4;               addCard.add(AppTheme.bodyLabel("Type:"),    gc);
        gc.gridx = 5;               addCard.add(typeCombo,  gc);

        JButton addBtn    = AppTheme.primaryButton("Add Coupon");
        JButton deleteBtn = AppTheme.dangerButton("Delete Selected");

        addBtn.addActionListener(e -> {
            String code = codeField.getText().trim().toUpperCase();
            String val  = valueField.getText().trim();
            if (code.isEmpty() || val.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Enter coupon code and value.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                double value = Double.parseDouble(val);
                if (value <= 0) throw new NumberFormatException();
                boolean isFlat = typeCombo.getSelectedIndex() == 1;
                if (!isFlat && value > 100) { JOptionPane.showMessageDialog(this, "Percentage cannot exceed 100.", "Error", JOptionPane.ERROR_MESSAGE); return; }
                db.addCoupon(new Coupon(code, value, isFlat));
                codeField.setText(""); valueField.setText("");
                refresh();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid positive number for value.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { JOptionPane.showMessageDialog(this, "Select a coupon to delete.", "Error", JOptionPane.ERROR_MESSAGE); return; }
            String code = (String) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete coupon \"" + code + "\"?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) { db.deleteCoupon(code); refresh(); }
        });

        gc.gridx = 6; gc.gridy = 0; gc.insets = new Insets(6, 16, 6, 8);
        addCard.add(addBtn, gc);

        bottom.add(addCard,    BorderLayout.CENTER);
        bottom.add(deleteBtn,  BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    public void refresh() {
        tableModel.setRowCount(0);
        for (Coupon c : db.getAllCoupons()) {
            tableModel.addRow(new Object[]{
                c.getCode(),
                c.isFlatDiscount() ? "Flat (₹)" : "Percentage (%)",
                c.getValue(),
                c.getDescription()
            });
        }
    }
}
