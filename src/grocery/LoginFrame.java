package grocery;

import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final DatabaseManager db;
    private JTextField    usernameField;
    private JPasswordField passwordField;
    private JLabel        errorLabel;

    public LoginFrame(DatabaseManager db) {
        this.db = db;
        setTitle("Grocery Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(460, 520);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    private void buildUI() {
        // Background panel with gradient
        JPanel bg = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, AppTheme.PRIMARY_DARK,
                                                     getWidth(), getHeight(), AppTheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        // White card
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(35, 40, 35, 40));
        card.setPreferredSize(new Dimension(360, 430));

        // Logo
        JLabel logo = new JLabel("🛒", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel appName = new JLabel("GroceryPro", SwingConstants.CENTER);
        appName.setFont(new Font("Segoe UI", Font.BOLD, 24));
        appName.setForeground(AppTheme.PRIMARY);
        appName.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Management System", SwingConstants.CENTER);
        subtitle.setFont(AppTheme.FONT_SMALL);
        subtitle.setForeground(AppTheme.TEXT_MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Username field
        JPanel usernamePanel = new JPanel();
        usernamePanel.setLayout(new BoxLayout(usernamePanel, BoxLayout.Y_AXIS));
        usernamePanel.setBackground(Color.WHITE);
        usernamePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernamePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(AppTheme.FONT_BODY);
        userLabel.setForeground(AppTheme.TEXT_MAIN);
        usernameField = AppTheme.styledField(15);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        usernamePanel.add(userLabel);
        usernamePanel.add(Box.createVerticalStrut(4));
        usernamePanel.add(usernameField);

        // Password field
        JPanel passwordPanel = new JPanel();
        passwordPanel.setLayout(new BoxLayout(passwordPanel, BoxLayout.Y_AXIS));
        passwordPanel.setBackground(Color.WHITE);
        passwordPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(AppTheme.FONT_BODY);
        passLabel.setForeground(AppTheme.TEXT_MAIN);
        passwordField = new JPasswordField(15);
        passwordField.setFont(AppTheme.FONT_BODY);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AppTheme.BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        passwordPanel.add(passLabel);
        passwordPanel.add(Box.createVerticalStrut(4));
        passwordPanel.add(passwordField);

        // Error label
        errorLabel = new JLabel(" ");
        errorLabel.setFont(AppTheme.FONT_SMALL);
        errorLabel.setForeground(AppTheme.DANGER);
        errorLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Login button
        JButton loginBtn = AppTheme.primaryButton("LOGIN");
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        loginBtn.addActionListener(e -> doLogin());

        // Enter key shortcuts
        passwordField.addActionListener(e -> doLogin());
        usernameField.addActionListener(e -> passwordField.requestFocus());

        // Hint
        JLabel hint = new JLabel("Default: admin / admin123", SwingConstants.CENTER);
        hint.setFont(AppTheme.FONT_SMALL);
        hint.setForeground(AppTheme.TEXT_MUTED);
        hint.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Add everything to card
        card.add(logo);
        card.add(Box.createVerticalStrut(6));
        card.add(appName);
        card.add(subtitle);
        card.add(Box.createVerticalStrut(24));
        card.add(usernamePanel);
        card.add(Box.createVerticalStrut(12));
        card.add(passwordPanel);
        card.add(Box.createVerticalStrut(8));
        card.add(errorLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(16));
        card.add(hint);

        bg.add(card);
        setContentPane(bg);
    }

    private void doLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        User u = db.authenticate(user, pass);
        if (u != null) {
            dispose();
            new MainFrame(db, u).setVisible(true);
        } else {
            errorLabel.setText("Invalid username or password.");
            passwordField.setText("");
        }
    }
}
