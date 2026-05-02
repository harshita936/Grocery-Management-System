package grocery;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BillingPanel extends JPanel {

    private final DatabaseManager db;
    private final User currentUser;

    private List<CartItem> cart = new ArrayList<>();
    private JTable cartTable;
    private DefaultTableModel cartModel;

    private JComboBox<String> itemCombo;
    private JTextField qtyField;
    private JLabel subtotalLabel, discountLabel, totalLabel;
    private JTextField couponField;
    private JLabel couponStatusLabel;
    private Coupon appliedCoupon = null;

    private static final String[] CART_COLS = {"#", "Item Name", "Unit Price (₹)", "Qty", "Subtotal (₹)"};

    public BillingPanel(DatabaseManager db, User currentUser) {
        this.db = db;
        this.currentUser = currentUser;
        setLayout(new BorderLayout(16, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        buildUI();
    }

    private void buildUI() {
        JLabel title = AppTheme.headerLabel("🛒 Billing & Cart");
        title.setFont(AppTheme.FONT_TITLE);
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 16, 0));
        add(title, BorderLayout.NORTH);

        // ── Left: item selector + cart ─────────────
        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setBackground(AppTheme.BG_MAIN);

        // Item selector card
        JPanel selectorCard = AppTheme.card();
        selectorCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 6));

        List<GroceryItem> items = db.getAllItems();
        String[] itemNames = items.stream()
            .map(g -> "[" + g.getId() + "] " + g.getName() + " - ₹" + g.getPrice())
            .toArray(String[]::new);

        itemCombo = new JComboBox<>(itemNames);
        itemCombo.setFont(AppTheme.FONT_BODY);
        itemCombo.setPreferredSize(new Dimension(320, 36));

        qtyField = AppTheme.styledField(4);
        qtyField.setText("1");
        qtyField.setMaximumSize(new Dimension(60, 36));
        qtyField.setPreferredSize(new Dimension(60, 36));

        JButton addToCartBtn = AppTheme.primaryButton("Add to Cart");
        addToCartBtn.addActionListener(e -> addToCart());
        qtyField.addActionListener(e -> addToCart());

        selectorCard.add(new JLabel("Item:"));
        selectorCard.add(itemCombo);
        selectorCard.add(new JLabel("Qty:"));
        selectorCard.add(qtyField);
        selectorCard.add(addToCartBtn);

        // Cart table
        cartModel = new DefaultTableModel(CART_COLS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        AppTheme.styleTable(cartTable);
        int[] widths = {40, 200, 120, 60, 120};
        for (int i = 0; i < widths.length; i++)
            cartTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        JScrollPane scroll = new JScrollPane(cartTable);
        scroll.setBorder(BorderFactory.createLineBorder(AppTheme.BORDER));

        JButton removeBtn = AppTheme.dangerButton("Remove Selected");
        removeBtn.addActionListener(e -> removeFromCart());
        JButton clearBtn  = AppTheme.accentButton("Clear Cart");
        clearBtn.addActionListener(e -> { cart.clear(); refreshCart(); });

        JPanel cartBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        cartBtns.setBackground(AppTheme.BG_MAIN);
        cartBtns.add(removeBtn);
        cartBtns.add(clearBtn);

        left.add(selectorCard, BorderLayout.NORTH);
        left.add(scroll,       BorderLayout.CENTER);
        left.add(cartBtns,     BorderLayout.SOUTH);

        // ── Right: summary + coupon + checkout ─────
        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setBackground(AppTheme.BG_MAIN);
        right.setPreferredSize(new Dimension(280, getHeight()));

        // Summary card
        JPanel summaryCard = AppTheme.card();
        summaryCard.setLayout(new BoxLayout(summaryCard, BoxLayout.Y_AXIS));

        summaryCard.add(boldLabel("Bill Summary"));
        summaryCard.add(Box.createVerticalStrut(12));

        subtotalLabel = infoLabel("Subtotal:   ₹0.00");
        discountLabel = infoLabel("Discount:   ₹0.00");
        discountLabel.setForeground(AppTheme.SUCCESS);
        totalLabel    = boldAmountLabel("TOTAL:   ₹0.00");

        summaryCard.add(subtotalLabel);
        summaryCard.add(Box.createVerticalStrut(6));
        summaryCard.add(discountLabel);
        summaryCard.add(new JSeparator());
        summaryCard.add(Box.createVerticalStrut(6));
        summaryCard.add(totalLabel);

        // Coupon card
        JPanel couponCard = AppTheme.card();
        couponCard.setLayout(new BoxLayout(couponCard, BoxLayout.Y_AXIS));
        couponCard.add(boldLabel("🏷️ Apply Coupon"));
        couponCard.add(Box.createVerticalStrut(10));

        couponField = AppTheme.styledField(12);
        couponField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));

        JButton applyBtn  = AppTheme.primaryButton("Apply");
        JButton removeC   = AppTheme.dangerButton("Remove");
        applyBtn.addActionListener(e  -> applyCoupon());
        removeC.addActionListener(e   -> removeCoupon());

        JPanel couponBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        couponBtns.setBackground(Color.WHITE);
        couponBtns.add(applyBtn);
        couponBtns.add(removeC);

        couponStatusLabel = new JLabel(" ");
        couponStatusLabel.setFont(AppTheme.FONT_SMALL);

        couponCard.add(couponField);
        couponCard.add(Box.createVerticalStrut(8));
        couponCard.add(couponBtns);
        couponCard.add(couponStatusLabel);

        // Available coupons hint
        JPanel availCard = AppTheme.card();
        availCard.setLayout(new BoxLayout(availCard, BoxLayout.Y_AXIS));
        availCard.add(boldLabel("Available Coupons"));
        availCard.add(Box.createVerticalStrut(6));
        for (Coupon c : db.getAllCoupons()) {
            JLabel lbl = new JLabel("• " + c.getCode() + " — " + c.getDescription());
            lbl.setFont(AppTheme.FONT_SMALL);
            lbl.setForeground(AppTheme.TEXT_MUTED);
            availCard.add(lbl);
        }

        // Checkout button
        JButton checkoutBtn = AppTheme.primaryButton("💳 CHECKOUT");
        checkoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        checkoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        checkoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        checkoutBtn.addActionListener(e -> checkout());

        right.add(summaryCard);
        right.add(Box.createVerticalStrut(12));
        right.add(couponCard);
        right.add(Box.createVerticalStrut(12));
        right.add(availCard);
        right.add(Box.createVerticalGlue());
        right.add(checkoutBtn);

        add(left,  BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
    }

    // ── Add item to cart ──────────────────────────
    private void addToCart() {
        int selIdx = itemCombo.getSelectedIndex();
        if (selIdx < 0) return;

        List<GroceryItem> items = db.getAllItems();
        if (selIdx >= items.size()) return;
        GroceryItem gi = items.get(selIdx);

        int qty;
        try {
            qty = Integer.parseInt(qtyField.getText().trim());
            if (qty <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid quantity (1 or more).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (qty > gi.getQuantity()) {
            JOptionPane.showMessageDialog(this,
                "Only " + gi.getQuantity() + " units available for \"" + gi.getName() + "\".",
                "Insufficient Stock", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Check if already in cart — update qty
        for (CartItem ci : cart) {
            if (ci.getItemId() == gi.getId()) {
                int newQty = ci.getQuantity() + qty;
                if (newQty > gi.getQuantity()) {
                    JOptionPane.showMessageDialog(this, "Cannot add more than available stock.", "Stock Limit", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                ci.setQuantity(newQty);
                refreshCart();
                return;
            }
        }

        cart.add(new CartItem(gi.getId(), gi.getName(), gi.getPrice(), qty));
        refreshCart();
        qtyField.setText("1");
    }

    // ── Remove selected row from cart ─────────────
    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an item to remove.", "Error", JOptionPane.ERROR_MESSAGE); return; }
        cart.remove(row);
        refreshCart();
    }

    // ── Refresh cart table + totals ───────────────
    private void refreshCart() {
        cartModel.setRowCount(0);
        double subtotal = 0;
        for (int i = 0; i < cart.size(); i++) {
            CartItem ci = cart.get(i);
            cartModel.addRow(new Object[]{i+1, ci.getItemName(),
                String.format("%.2f", ci.getUnitPrice()),
                ci.getQuantity(),
                String.format("%.2f", ci.getSubtotal())});
            subtotal += ci.getSubtotal();
        }
        double discount = appliedCoupon != null ? appliedCoupon.applyDiscount(subtotal) : 0;
        double total    = subtotal - discount;

        subtotalLabel.setText(String.format("Subtotal:   ₹%.2f", subtotal));
        discountLabel.setText(String.format("Discount:   -₹%.2f", discount));
        totalLabel.setText   (String.format("TOTAL:   ₹%.2f",    total));
    }

    // ── Apply coupon ──────────────────────────────
    private void applyCoupon() {
        String code = couponField.getText().trim();
        if (code.isEmpty()) return;
        Coupon c = db.validateCoupon(code);
        if (c != null) {
            appliedCoupon = c;
            couponStatusLabel.setText("✅ Applied: " + c.getDescription());
            couponStatusLabel.setForeground(AppTheme.SUCCESS);
        } else {
            couponStatusLabel.setText("❌ Invalid coupon code.");
            couponStatusLabel.setForeground(AppTheme.DANGER);
        }
        refreshCart();
    }

    private void removeCoupon() {
        appliedCoupon = null;
        couponField.setText("");
        couponStatusLabel.setText(" ");
        refreshCart();
    }

    // ── Checkout ──────────────────────────────────
    private void checkout() {
        if (cart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double subtotal  = cart.stream().mapToDouble(CartItem::getSubtotal).sum();
        double discount  = appliedCoupon != null ? appliedCoupon.applyDiscount(subtotal) : 0;
        double total     = subtotal - discount;
        String couponStr = appliedCoupon != null ? appliedCoupon.getCode() : "None";

        // Confirm
        int confirm = JOptionPane.showConfirmDialog(this,
            String.format("Subtotal: ₹%.2f\nDiscount: ₹%.2f\nTotal: ₹%.2f\n\nConfirm checkout?",
                          subtotal, discount, total),
            "Confirm Checkout", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        Bill bill = new Bill(db.getNextBillId(), new ArrayList<>(cart),
                             subtotal, discount, total, couponStr, currentUser.getFullName());
        db.saveBill(bill);

        // Show receipt
        showReceipt(bill);

        // Reset cart
        cart.clear();
        appliedCoupon = null;
        couponField.setText("");
        couponStatusLabel.setText(" ");
        refreshCart();
    }

    // ── Receipt dialog ────────────────────────────
    private void showReceipt(Bill bill) {
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Receipt", true);
        dlg.setSize(420, 560);
        dlg.setLocationRelativeTo(this);

        JTextArea receipt = new JTextArea();
        receipt.setFont(AppTheme.FONT_MONO);
        receipt.setEditable(false);
        receipt.setBackground(Color.WHITE);
        receipt.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));

        StringBuilder sb = new StringBuilder();
        sb.append("══════════════════════════════\n");
        sb.append("         GROCRYPRO\n");
        sb.append("    Grocery Management System\n");
        sb.append("══════════════════════════════\n");
        sb.append("Bill #: ").append(bill.getId()).append("\n");
        sb.append("Date  : ").append(bill.getDateTime()).append("\n");
        sb.append("Cashier: ").append(bill.getCashierName()).append("\n");
        sb.append("──────────────────────────────\n");
        sb.append(String.format("%-20s %4s %8s\n", "Item", "Qty", "Amount"));
        sb.append("──────────────────────────────\n");
        for (CartItem ci : bill.getItems()) {
            String name = ci.getItemName().length() > 18
                ? ci.getItemName().substring(0, 17) + "." : ci.getItemName();
            sb.append(String.format("%-20s %4d %8.2f\n", name, ci.getQuantity(), ci.getSubtotal()));
        }
        sb.append("──────────────────────────────\n");
        sb.append(String.format("%-24s %8.2f\n", "Subtotal:", bill.getSubtotal()));
        if (bill.getDiscount() > 0)
            sb.append(String.format("%-24s -%7.2f\n", "Discount (" + bill.getCouponUsed() + "):", bill.getDiscount()));
        sb.append(String.format("%-24s %8.2f\n", "TOTAL:", bill.getTotal()));
        sb.append("══════════════════════════════\n");
        sb.append("    Thank you for shopping!\n");
        sb.append("══════════════════════════════\n");

        receipt.setText(sb.toString());

        JButton closeBtn = AppTheme.primaryButton("Close");
        closeBtn.addActionListener(e -> dlg.dispose());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottom.setBackground(Color.WHITE);
        bottom.add(closeBtn);

        dlg.add(new JScrollPane(receipt), BorderLayout.CENTER);
        dlg.add(bottom, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ── Label helpers ─────────────────────────────
    private JLabel boldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_HEADER);
        l.setForeground(AppTheme.TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel infoLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(AppTheme.FONT_BODY);
        l.setForeground(AppTheme.TEXT_MAIN);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JLabel boldAmountLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 16));
        l.setForeground(AppTheme.PRIMARY);
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }
}
