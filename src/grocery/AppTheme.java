package grocery;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

/**
 * AppTheme - central styling class.
 * Change colors here to restyle the whole app.
 */
public class AppTheme {

    // ── Colors ───────────────────────────────────
    public static final Color PRIMARY       = new Color(0x1A6B3C);   // deep green
    public static final Color PRIMARY_DARK  = new Color(0x134D2B);
    public static final Color PRIMARY_LIGHT = new Color(0x2E8B57);
    public static final Color ACCENT        = new Color(0xF5A623);   // warm orange
    public static final Color DANGER        = new Color(0xE53935);
    public static final Color SUCCESS       = new Color(0x2E7D32);
    public static final Color WARNING       = new Color(0xF57C00);
    public static final Color BG_MAIN       = new Color(0xF4F6F8);
    public static final Color BG_CARD       = Color.WHITE;
    public static final Color BG_SIDEBAR    = new Color(0x1A3C2B);
    public static final Color TEXT_MAIN     = new Color(0x212121);
    public static final Color TEXT_MUTED    = new Color(0x757575);
    public static final Color TABLE_HEADER  = new Color(0x1A6B3C);
    public static final Color TABLE_ALT     = new Color(0xF1F8F4);
    public static final Color BORDER        = new Color(0xDDE3E8);
    public static final Color LOW_STOCK_ROW = new Color(0xFFF3E0);

    // ── Fonts ─────────────────────────────────────
    public static final Font FONT_TITLE  = new Font("Segoe UI", Font.BOLD,  22);
    public static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD,  15);
    public static final Font FONT_BODY   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL  = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO   = new Font("Consolas",  Font.PLAIN, 13);

    // ── Helpers ───────────────────────────────────
    public static JButton primaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(PRIMARY);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_HEADER);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 22, 10, 22));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(PRIMARY_DARK); }
            public void mouseExited (java.awt.event.MouseEvent e) { btn.setBackground(PRIMARY); }
        });
        return btn;
    }

    public static JButton dangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JButton accentButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BODY);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        return btn;
    }

    public static JTextField styledField(int columns) {
        JTextField f = new JTextField(columns);
        f.setFont(FONT_BODY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        return f;
    }

    public static JLabel headerLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(TEXT_MAIN);
        return lbl;
    }

    public static JLabel bodyLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BODY);
        lbl.setForeground(TEXT_MAIN);
        return lbl;
    }

    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(BG_CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1, true),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));
        return p;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(30);
        table.setShowGrid(true);
        table.setGridColor(BORDER);
        table.setBackground(BG_CARD);
        table.setSelectionBackground(PRIMARY_LIGHT);
        table.setSelectionForeground(Color.WHITE);
        table.setIntercellSpacing(new Dimension(1, 1));

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_HEADER);
        header.setBackground(TABLE_HEADER);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
    }

    public static JPanel statCard(String title, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBackground(color);
        p.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel t = new JLabel(title);
        t.setFont(FONT_SMALL);
        t.setForeground(new Color(255,255,255,200));

        JLabel v = new JLabel(value);
        v.setFont(new Font("Segoe UI", Font.BOLD, 26));
        v.setForeground(Color.WHITE);

        p.add(t, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}
