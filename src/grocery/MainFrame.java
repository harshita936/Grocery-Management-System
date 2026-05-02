package grocery;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private final DatabaseManager db;
    private final User currentUser;
    private JPanel contentArea;
    private JLabel welcomeLabel;

    // Panels (lazy-initialized)
    private InventoryPanel inventoryPanel;
    private BillingPanel   billingPanel;
    private CouponPanel    couponPanel;

    public MainFrame(DatabaseManager db, User currentUser) {
        this.db = db;
        this.currentUser = currentUser;
        setTitle("GroceryPro - " + currentUser.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1150, 720);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(900, 600));
        buildUI();
    }

    private void buildUI() {
        setLayout(new BorderLayout());

        // ── Sidebar ─────────────────────────────────
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AppTheme.BG_SIDEBAR);
        sidebar.setPreferredSize(new Dimension(200, getHeight()));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        // App logo in sidebar
        JLabel sidebarLogo = new JLabel("🛒 GroceryPro", SwingConstants.CENTER);
        sidebarLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        sidebarLogo.setForeground(Color.WHITE);
        sidebarLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        sidebarLogo.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        // User info
        JLabel userInfo = new JLabel("👤 " + currentUser.getFullName(), SwingConstants.CENTER);
        userInfo.setFont(AppTheme.FONT_SMALL);
        userInfo.setForeground(new Color(200, 230, 210));
        userInfo.setAlignmentX(Component.CENTER_ALIGNMENT);
        userInfo.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        JLabel roleLabel = new JLabel(currentUser.isAdmin() ? "Administrator" : "Staff", SwingConstants.CENTER);
        roleLabel.setFont(AppTheme.FONT_SMALL);
        roleLabel.setForeground(AppTheme.ACCENT);
        roleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255,255,255,40));
        sep.setMaximumSize(new Dimension(180, 2));
        sep.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(sidebarLogo);
        sidebar.add(userInfo);
        sidebar.add(roleLabel);
        sidebar.add(Box.createVerticalStrut(16));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(16));

        // Nav buttons
        sidebar.add(navButton("🏠  Dashboard",  () -> showDashboard()));
        sidebar.add(navButton("📦  Inventory",  () -> showInventory()));
        sidebar.add(navButton("🛒  Billing",     () -> showBilling()));
        if (currentUser.isAdmin()) {
            sidebar.add(navButton("🏷️  Coupons",  () -> showCoupons()));
        }
        sidebar.add(Box.createVerticalGlue());

        // Logout button at bottom
        JButton logoutBtn = new JButton("⬅  Logout");
        logoutBtn.setBackground(new Color(180, 40, 40));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFont(AppTheme.FONT_BODY);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorderPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setMaximumSize(new Dimension(180, 40));
        logoutBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame(db).setVisible(true);
        });
        sidebar.add(logoutBtn);

        // ── Content area ─────────────────────────────
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(AppTheme.BG_MAIN);

        add(sidebar, BorderLayout.WEST);
        add(contentArea, BorderLayout.CENTER);

        // Show dashboard by default
        showDashboard();
    }

    // ── Nav button helper ─────────────────────────
    private JButton navButton(String text, Runnable action) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(200, 44));
        btn.setMinimumSize(new Dimension(200, 44));
        btn.setPreferredSize(new Dimension(200, 44));
        btn.setBackground(AppTheme.BG_SIDEBAR);
        btn.setForeground(new Color(200, 230, 210));
        btn.setFont(AppTheme.FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                btn.setBackground(AppTheme.PRIMARY);
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                btn.setBackground(AppTheme.BG_SIDEBAR);
                btn.setForeground(new Color(200, 230, 210));
            }
        });
        btn.addActionListener(e -> action.run());
        return btn;
    }

    // ── Panel switcher ────────────────────────────
    private void setContent(JComponent panel) {
        contentArea.removeAll();
        contentArea.add(panel, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    // ── Dashboard ─────────────────────────────────
    private void showDashboard() {
        JPanel dash = new JPanel(new BorderLayout(0, 20));
        dash.setBackground(AppTheme.BG_MAIN);
        dash.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        // Header
        JLabel title = AppTheme.headerLabel("Dashboard");
        title.setFont(AppTheme.FONT_TITLE);

        // Stats row
        List<GroceryItem> items    = db.getAllItems();
        List<Bill>        bills    = db.getAllBills();
        List<GroceryItem> lowStock = db.getLowStockItems();
        double totalRevenue = bills.stream().mapToDouble(Bill::getTotal).sum();

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setBackground(AppTheme.BG_MAIN);
        statsRow.add(AppTheme.statCard("Total Items",     String.valueOf(items.size()),    AppTheme.PRIMARY));
        statsRow.add(AppTheme.statCard("Total Bills",     String.valueOf(bills.size()),    AppTheme.PRIMARY_LIGHT));
        statsRow.add(AppTheme.statCard("Low Stock",       String.valueOf(lowStock.size()), AppTheme.WARNING));
        statsRow.add(AppTheme.statCard("Revenue (₹)",     String.format("%.0f", totalRevenue), AppTheme.ACCENT));

        // Low stock alert panel
        JPanel alertPanel = AppTheme.card();
        alertPanel.setLayout(new BorderLayout(0, 10));
        JLabel alertTitle = AppTheme.headerLabel("⚠ Low Stock Alerts");
        alertTitle.setForeground(AppTheme.WARNING);
        alertPanel.add(alertTitle, BorderLayout.NORTH);

        if (lowStock.isEmpty()) {
            JLabel ok = AppTheme.bodyLabel("✅  All items are well stocked.");
            ok.setForeground(AppTheme.SUCCESS);
            alertPanel.add(ok, BorderLayout.CENTER);
        } else {
            String[] cols = {"ID", "Item Name", "Category", "Current Qty", "Min Required"};
            Object[][] data = new Object[lowStock.size()][5];
            for (int i = 0; i < lowStock.size(); i++) {
                GroceryItem g = lowStock.get(i);
                data[i] = new Object[]{g.getId(), g.getName(), g.getCategory(),
                                       g.getQuantity(), g.getLowStockThreshold()};
            }
            JTable t = new JTable(data, cols) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            AppTheme.styleTable(t);
            alertPanel.add(new JScrollPane(t), BorderLayout.CENTER);
        }

        // Recent bills
        JPanel billPanel = AppTheme.card();
        billPanel.setLayout(new BorderLayout(0, 10));
        billPanel.add(AppTheme.headerLabel("📋 Recent Bills"), BorderLayout.NORTH);

        int count = Math.min(5, bills.size());
        String[] bCols = {"Bill #", "Date/Time", "Items", "Total (₹)", "Cashier"};
        Object[][] bData = new Object[count][5];
        for (int i = 0; i < count; i++) {
            Bill b = bills.get(bills.size() - 1 - i);
            bData[i] = new Object[]{b.getId(), b.getDateTime(),
                                    b.getItems().size() + " items",
                                    String.format("%.2f", b.getTotal()), b.getCashierName()};
        }
        JTable bt = new JTable(bData, bCols) { public boolean isCellEditable(int r, int c) { return false; } };
        AppTheme.styleTable(bt);
        billPanel.add(new JScrollPane(bt), BorderLayout.CENTER);

        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 0));
        bottom.setBackground(AppTheme.BG_MAIN);
        bottom.add(alertPanel);
        bottom.add(billPanel);

        dash.add(title,    BorderLayout.NORTH);
        dash.add(statsRow, BorderLayout.CENTER);
        dash.add(bottom,   BorderLayout.SOUTH);

        setContent(dash);
    }

    private void showInventory() {
        if (inventoryPanel == null) inventoryPanel = new InventoryPanel(db, currentUser);
        else inventoryPanel.refresh();
        setContent(inventoryPanel);
    }

    private void showBilling() {
        billingPanel = new BillingPanel(db, currentUser); // always fresh cart
        setContent(billingPanel);
    }

    private void showCoupons() {
        if (couponPanel == null) couponPanel = new CouponPanel(db);
        else couponPanel.refresh();
        setContent(couponPanel);
    }
}
