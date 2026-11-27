package projek;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;

/**
 * Halaman login dua kolom: panel branding di kiri, form login di kanan.
 */
public class LoginFrame extends JFrame {

    private final UserDAO userDAO = SpringContext.get(UserDAO.class);

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;
    private JButton btnBatal;
    private JLabel lblPesan;

    public LoginFrame() {
        Tema.pasang();
        setTitle("Login - Sistem Absensi Siswa");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Tema.CARD);
        root.add(buatPanelBranding(), BorderLayout.WEST);
        root.add(buatPanelForm(), BorderLayout.CENTER);
        setContentPane(root);

        setSize(900, 560);
        setLocationRelativeTo(null);
        getRootPane().setDefaultButton(btnLogin);
        getRootPane().getInputMap(JPanel.WHEN_IN_FOCUSED_WINDOW)
                .put(javax.swing.KeyStroke.getKeyStroke("ESCAPE"), "tutup");
        getRootPane().getActionMap().put("tutup", new javax.swing.AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });

        btnLogin.addActionListener(e -> doLogin());
        btnBatal.addActionListener(e -> System.exit(0));
        txtPass.addActionListener(e -> doLogin());
    }

    private JPanel buatPanelBranding() {
        Tema.PanelGradasi panel = new Tema.PanelGradasi();
        panel.setLayout(new GridBagLayout());
        panel.setPreferredSize(new Dimension(420, 560));

        JPanel isi = new JPanel();
        isi.setOpaque(false);
        isi.setLayout(new BoxLayout(isi, BoxLayout.Y_AXIS));
        isi.setBorder(new EmptyBorder(0, 46, 0, 46));

        JLabel chip = new JLabel("  SISTEM AKADEMIK  ");
        chip.setFont(new Font("Segoe UI", Font.BOLD, 11));
        chip.setForeground(new Color(0xBF, 0xD3, 0xFF));
        chip.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0x3B, 0x5B, 0xB0), 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        chip.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul1 = new JLabel("Sistem Absensi");
        judul1.setFont(new Font("Segoe UI", Font.BOLD, 34));
        judul1.setForeground(Color.WHITE);
        judul1.setAlignmentX(LEFT_ALIGNMENT);

        JLabel judul2 = new JLabel("Siswa");
        judul2.setFont(new Font("Segoe UI", Font.BOLD, 34));
        judul2.setForeground(new Color(0x93, 0xB4, 0xFD));
        judul2.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("<html>Catat kehadiran, kelola data siswa,<br>dan cetak laporan absensi.</html>");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        sub.setForeground(new Color(0xC7, 0xD2, 0xE0));
        sub.setAlignmentX(LEFT_ALIGNMENT);

        JPanel fitur = new JPanel();
        fitur.setOpaque(false);
        fitur.setLayout(new BoxLayout(fitur, BoxLayout.Y_AXIS));
        fitur.setAlignmentX(LEFT_ALIGNMENT);
        String[] daftar = {
            "Data tersimpan di MySQL",
            "Rekap otomatis per status",
            "Laporan PDF siap cetak"
        };
        for (String d : daftar) {
            JLabel l = new JLabel("\u2022  " + d);
            l.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            l.setForeground(new Color(0xA9, 0xB6, 0xC8));
            l.setBorder(new EmptyBorder(3, 0, 3, 0));
            fitur.add(l);
        }

        JLabel footer = new JLabel("Julian Fadzli \u00b7 50423669 \u00b7 4IA24");
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setForeground(new Color(0x7C, 0x8A, 0x9E));
        footer.setAlignmentX(LEFT_ALIGNMENT);

        isi.add(chip);
        isi.add(Box.createVerticalStrut(22));
        isi.add(judul1);
        isi.add(judul2);
        isi.add(Box.createVerticalStrut(14));
        isi.add(sub);
        isi.add(Box.createVerticalStrut(26));
        isi.add(fitur);
        isi.add(Box.createVerticalStrut(40));
        isi.add(footer);

        panel.add(isi);
        return panel;
    }

    private JPanel buatPanelForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Tema.CARD);
        panel.setBorder(BorderFactory.createMatteBorder(0, 1, 0, 0, Tema.BORDER));

        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setPreferredSize(new Dimension(300, 400));

        JLabel judul = new JLabel("Masuk ke akun");
        judul.setFont(new Font("Segoe UI", Font.BOLD, 24));
        judul.setForeground(Tema.TEXT);
        judul.setAlignmentX(LEFT_ALIGNMENT);

        JLabel sub = new JLabel("Masukkan username dan password Anda.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(Tema.MUTED);
        sub.setAlignmentX(LEFT_ALIGNMENT);

        txtUser = Tema.field("contoh: admin");
        txtUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUser.setAlignmentX(LEFT_ALIGNMENT);

        txtPass = new JPasswordField();
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPass.putClientProperty("JTextField.placeholderText", "password");
        txtPass.putClientProperty("JTextField.showClearButton", true);
        txtPass.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPass.setAlignmentX(LEFT_ALIGNMENT);

        btnLogin = Tema.tombol("Login");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnLogin.setAlignmentX(LEFT_ALIGNMENT);

        btnBatal = new JButton("Keluar");
        btnBatal.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnBatal.setForeground(Tema.MUTED);
        btnBatal.setContentAreaFilled(false);
        btnBatal.setBorderPainted(false);
        btnBatal.setFocusPainted(false);
        btnBatal.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnBatal.setAlignmentX(LEFT_ALIGNMENT);

        lblPesan = new JLabel(" ");
        lblPesan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblPesan.setForeground(Tema.DANGER);
        lblPesan.setAlignmentX(LEFT_ALIGNMENT);

        JLabel hint = new JLabel("<html><span style='color:#94A3B8'>Akun demo</span><br>"
                + "admin / admin123 &middot; guru / guru123</html>");
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        hint.setForeground(Tema.MUTED);
        hint.setAlignmentX(LEFT_ALIGNMENT);

        JLabel labelUser = Tema.labelField("USERNAME");
        labelUser.setAlignmentX(LEFT_ALIGNMENT);
        JLabel labelPass = Tema.labelField("PASSWORD");
        labelPass.setAlignmentX(LEFT_ALIGNMENT);

        form.add(judul);
        form.add(Box.createVerticalStrut(6));
        form.add(sub);
        form.add(Box.createVerticalStrut(26));
        form.add(labelUser);
        form.add(txtUser);
        form.add(Box.createVerticalStrut(16));
        form.add(labelPass);
        form.add(txtPass);
        form.add(Box.createVerticalStrut(10));
        form.add(lblPesan);
        form.add(Box.createVerticalStrut(10));
        form.add(btnLogin);
        form.add(Box.createVerticalStrut(14));
        form.add(btnBatal);
        form.add(Box.createVerticalStrut(24));
        form.add(hint);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 10, 0, 10);
        panel.add(form, gbc);
        return panel;
    }

    private void doLogin() {
        String username = txtUser.getText().trim();
        String password = new String(txtPass.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            lblPesan.setForeground(Tema.DANGER);
            lblPesan.setText("Username dan password wajib diisi!");
            return;
        }

        lblPesan.setForeground(Tema.MUTED);
        lblPesan.setText("Memproses...");
        btnLogin.setEnabled(false);

        User user = userDAO.login(username, password);

        if (user == null) {
            lblPesan.setForeground(Tema.DANGER);
            lblPesan.setText("Username / password salah!");
            txtPass.setText("");
            btnLogin.setEnabled(true);
            return;
        }

        dispose();
        AttendanceGUI gui = new AttendanceGUI(user);
        gui.setVisible(true);
    }

    public static void main(String[] args) {
        Tema.pasang();
        java.awt.EventQueue.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
