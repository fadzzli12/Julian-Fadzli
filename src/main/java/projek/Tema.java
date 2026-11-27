package projek;

import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/**
 * Tema tampilan aplikasi: satu tempat untuk warna, font, dan komponen dasar
 * supaya seluruh layar (login, dashboard, tabel, tombol) terlihat konsisten.
 */
public final class Tema {

    // ---------- palet ----------
    public static final Color BG = new Color(0xF4, 0xF6, 0xFB);
    public static final Color CARD = Color.WHITE;
    public static final Color BORDER = new Color(0xE5, 0xEA, 0xF3);
    public static final Color TEXT = new Color(0x0F, 0x17, 0x2A);
    public static final Color MUTED = new Color(0x64, 0x74, 0x8B);
    public static final Color ACCENT = new Color(0x25, 0x63, 0xEB);
    public static final Color ACCENT_DARK = new Color(0x1D, 0x4E, 0xD8);
    public static final Color ACCENT_SOFT = new Color(0xE8, 0xEF, 0xFE);
    public static final Color SIDEBAR = new Color(0x0F, 0x17, 0x2A);
    public static final Color SIDEBAR_MUTED = new Color(0x94, 0xA3, 0xB8);
    public static final Color SUCCESS = new Color(0x15, 0x80, 0x3D);
    public static final Color SUCCESS_SOFT = new Color(0xDC, 0xFC, 0xE7);
    public static final Color WARN = new Color(0xB4, 0x53, 0x09);
    public static final Color WARN_SOFT = new Color(0xFE, 0xF3, 0xC7);
    public static final Color DANGER = new Color(0xB9, 0x1C, 0x1C);
    public static final Color DANGER_SOFT = new Color(0xFE, 0xE2, 0xE2);
    public static final Color INFO = new Color(0x03, 0x69, 0xA1);
    public static final Color INFO_SOFT = new Color(0xE0, 0xF2, 0xFE);

    private static final String FONT_FAMILY = "Segoe UI";

    private Tema() {
    }

    /** Dipanggil paling awal, sebelum komponen apa pun dibuat. */
    public static void pasang() {
        FlatLightLaf.setup();

        UIManager.put("defaultFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
        UIManager.put("Component.arc", 12);
        UIManager.put("Button.arc", 12);
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 1);
        UIManager.put("Component.focusColor", new Color(0x93, 0xB4, 0xFD));
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.disabledBorderColor", new Color(0xEE, 0xF1, 0xF6));
        UIManager.put("Component.arrowType", "chevron");

        UIManager.put("Button.margin", new Insets(8, 16, 8, 16));
        UIManager.put("Button.default.background", ACCENT);
        UIManager.put("Button.default.foreground", Color.WHITE);
        UIManager.put("Button.default.hoverBackground", ACCENT_DARK);
        UIManager.put("Button.default.pressedBackground", ACCENT_DARK);

        UIManager.put("Panel.background", BG);
        UIManager.put("TextField.margin", new Insets(8, 12, 8, 12));
        UIManager.put("PasswordField.margin", new Insets(8, 12, 8, 12));
        UIManager.put("ComboBox.background", Color.WHITE);

        UIManager.put("Table.rowHeight", 38);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", new Color(0xEE, 0xF1, 0xF7));
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        UIManager.put("Table.selectionBackground", ACCENT_SOFT);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", new Color(0xF8, 0xFA, 0xFD));
        UIManager.put("TableHeader.foreground", MUTED);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);

        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.thumbInsets", new Insets(2, 2, 2, 2));
        UIManager.put("ScrollBar.track", new Color(0xF1, 0xF4, 0xFA));

        UIManager.put("OptionPane.messageFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
        UIManager.put("ToolTip.background", SIDEBAR);
        UIManager.put("ToolTip.foreground", Color.WHITE);
    }

    // ---------- teks ----------
    public static JLabel label(String text, int size, int style, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font(FONT_FAMILY, style, size));
        l.setForeground(color);
        return l;
    }

    public static JLabel judul(String text) {
        return label(text, 22, Font.BOLD, TEXT);
    }

    public static JLabel subjudul(String text) {
        return label(text, 13, Font.PLAIN, MUTED);
    }

    public static JLabel teks(String text) {
        return label(text, 13, Font.PLAIN, TEXT);
    }

    public static JLabel teksKecil(String text) {
        return label(text, 12, Font.PLAIN, MUTED);
    }

    /** Label kecil di atas input (gaya form modern). */
    public static JLabel labelField(String text) {
        JLabel l = label(text, 12, Font.BOLD, MUTED);
        l.setBorder(new EmptyBorder(0, 2, 4, 0));
        return l;
    }

    // ---------- input ----------
    public static JTextField field(String placeholder) {
        JTextField f = new JTextField();
        f.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        f.putClientProperty("JTextField.placeholderText", placeholder);
        f.putClientProperty("JTextField.showClearButton", true);
        f.setPreferredSize(new Dimension(240, 38));
        return f;
    }

    // ---------- tombol ----------
    /** Tombol utama (biru penuh). */
    public static JButton tombol(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(FONT_FAMILY, Font.BOLD, 13));
        b.setForeground(Color.WHITE);
        b.setBackground(ACCENT);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(150, 40));
        return b;
    }

    /** Tombol kedua (putih bergaris). */
    public static JButton tombolGaris(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        b.setForeground(TEXT);
        b.setBackground(Color.WHITE);
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(140, 40));
        return b;
    }

    /** Tombol bahaya (merah lembut). */
    public static JButton tombolHapus(String text) {
        JButton b = tombolGaris(text);
        b.setForeground(DANGER);
        return b;
    }

    /** Tombol navigasi di sidebar. */
    public static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(0, 18, 0, 12));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setPreferredSize(new Dimension(200, 42));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.putClientProperty("JButton.selectedBackground", ACCENT);
        b.putClientProperty("JButton.selectedForeground", Color.WHITE);
        b.setForeground(SIDEBAR_MUTED);
        b.setBackground(SIDEBAR);
        b.putClientProperty("JButton.hoverBackground", new Color(0x1E, 0x29, 0x3B));
        b.putClientProperty("JButton.hoverForeground", Color.WHITE);
        return b;
    }

    // ---------- kartu / panel ----------
    public static Kartu kartu(LayoutManager layout) {
        Kartu k = new Kartu();
        k.setLayout(layout);
        return k;
    }

    public static Kartu kartu() {
        return kartu(null);
    }

    /** Panel putih bersudut tumpul dengan garis tepi halus. */
    public static class Kartu extends JPanel {

        private int radius = 16;

        public Kartu() {
            setOpaque(false);
            setBorder(new EmptyBorder(18, 20, 18, 20));
        }

        public void setRadius(int radius) {
            this.radius = radius;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.setColor(BORDER);
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Panel gradasi gelap untuk sisi kiri halaman login. */
    public static class PanelGradasi extends JPanel {

        public PanelGradasi() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x0B, 0x12, 0x22),
                    0, getHeight(), new Color(0x1E, 0x3A, 0x8A)));
            g2.fillRect(0, 0, getWidth(), getHeight());
            // aksen lingkaran lembut
            g2.setColor(new Color(0x25, 0x63, 0xEB, 60));
            g2.fillOval(-90, getHeight() - 220, 320, 320);
            g2.setColor(new Color(0x38, 0xBD, 0xF8, 40));
            g2.fillOval(getWidth() - 150, -90, 260, 260);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // ---------- tabel ----------
    public static void gayaTabel(JTable t) {
        t.setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
        t.setRowHeight(38);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setGridColor(new Color(0xEE, 0xF1, 0xF7));
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(ACCENT_SOFT);
        t.setSelectionForeground(TEXT);
        t.setFocusable(false);
        t.setFillsViewportHeight(true);
        t.setAutoCreateRowSorter(true);

        JTableHeader h = t.getTableHeader();
        h.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        h.setForeground(MUTED);
        h.setBackground(new Color(0xF8, 0xFA, 0xFD));
        h.setPreferredSize(new Dimension(h.getPreferredSize().width, 42));
        h.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        h.setReorderingAllowed(false);
        ((DefaultTableCellRenderer) h.getDefaultRenderer()).setHorizontalAlignment(SwingConstants.LEFT);
    }

    public static DefaultTableCellRenderer selTeks() {
        DefaultTableCellRenderer r = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                return c;
            }
        };
        r.setHorizontalAlignment(SwingConstants.LEFT);
        return r;
    }

    /** Renderer badge berwarna untuk kolom status (HADIR / IZIN / SAKIT / ALPA). */
    public static DefaultTableCellRenderer badgeStatus() {
        return new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
                setText(value == null ? "" : value.toString());
                setHorizontalAlignment(SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 14, 0, 14));
                setOpaque(true);
                setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
                return this;
            }

            @Override
            protected void paintComponent(Graphics g) {
                String v = getText() == null ? "" : getText().trim().toUpperCase();
                Color fg = TEXT;
                Color bg = new Color(0xEE, 0xF1, 0xF7);
                switch (v) {
                    case "HADIR":
                        fg = SUCCESS;
                        bg = SUCCESS_SOFT;
                        break;
                    case "IZIN":
                        fg = INFO;
                        bg = INFO_SOFT;
                        break;
                    case "SAKIT":
                        fg = WARN;
                        bg = WARN_SOFT;
                        break;
                    case "ALPA":
                        fg = DANGER;
                        bg = DANGER_SOFT;
                        break;
                    default:
                        break;
                }
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Font f = new Font(FONT_FAMILY, Font.BOLD, 11);
                g2.setFont(f);
                int tw = g2.getFontMetrics().stringWidth(v);
                int w = tw + 20;
                int h = 22;
                int x = 14;
                int y = (getHeight() - h) / 2;
                g2.setColor(bg);
                g2.fillRoundRect(x, y, w, h, 11, 11);
                g2.setColor(fg);
                g2.drawString(v, x + 10, y + h / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                g2.dispose();
            }
        };
    }

    /** Kartu statistik untuk dashboard: angka besar + label kecil. */
    public static Kartu kartuStatistik(String judul, String nilai, Color aksen) {
        Kartu k = kartu(new java.awt.BorderLayout(0, 6));
        k.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel bar = new JPanel();
        bar.setOpaque(false);
        bar.setPreferredSize(new Dimension(36, 4));
        bar.setBackground(aksen);

        JPanel garis = new JPanel(new java.awt.BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(aksen);
                g2.fillRoundRect(0, 0, 34, 4, 4, 4);
                g2.dispose();
            }
        };
        garis.setOpaque(false);
        garis.setPreferredSize(new Dimension(34, 12));

        JLabel lJudul = label(judul, 12, Font.BOLD, MUTED);
        JLabel lNilai = label(nilai, 26, Font.BOLD, TEXT);
        k.add(garis, java.awt.BorderLayout.NORTH);
        JPanel isi = new JPanel(new java.awt.BorderLayout(0, 2));
        isi.setOpaque(false);
        isi.add(lJudul, java.awt.BorderLayout.NORTH);
        isi.add(lNilai, java.awt.BorderLayout.CENTER);
        k.add(isi, java.awt.BorderLayout.CENTER);
        return k;
    }

    /** Tinggi seragam untuk komponen baris form. */
    public static void samakanTinggi(JComponent... cs) {
        for (JComponent c : cs) {
            c.setPreferredSize(new Dimension(c.getPreferredSize().width, 38));
        }
    }

    /** Item navigasi sidebar yang menggambar sendiri latar aktif dan hover. */
    public static class NavItem extends JButton {

        private boolean aktif;
        private boolean hover;

        public NavItem(String text) {
            super(text);
            setFont(new Font(FONT_FAMILY, Font.PLAIN, 13));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 20, 0, 12));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            setPreferredSize(new Dimension(200, 42));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            setForeground(aktif ? Color.WHITE : SIDEBAR_MUTED);
            setFont(new Font(FONT_FAMILY, aktif ? Font.BOLD : Font.PLAIN, 13));
            repaint();
        }

        public boolean isAktif() {
            return aktif;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (aktif) {
                g2.setColor(ACCENT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            } else if (hover) {
                g2.setColor(new Color(255, 255, 255, 20));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
