package projek;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.RowFilter;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Jendela utama aplikasi: sidebar navigasi + area konten berbasis CardLayout.
 * Semua logika data tetap memakai DAO dan service yang sama seperti sebelumnya.
 */
public class AttendanceGUI extends JFrame {

    private static final DateTimeFormatter FMT_TGL =
            DateTimeFormatter.ofPattern("dd MMM yyyy", new Locale("id", "ID"));

    private final StudentDAO studentDAO = SpringContext.get(StudentDAO.class);
    private final AttendanceDAO attendanceDAO = SpringContext.get(AttendanceDAO.class);
    private final AttendanceService service = SpringContext.get(AttendanceService.class);
    private final ReportService reportService = SpringContext.get(ReportService.class);

    private User currentUser;

    private final CardLayout kartuLayout = new CardLayout();
    private final JPanel konten = new JPanel(kartuLayout);
    private final JLabel lblHalaman = Tema.judul("Beranda");
    private final JLabel lblKetHalaman = Tema.subjudul("Ringkasan data absensi hari ini");
    private final Map<String, Tema.NavItem> nav = new LinkedHashMap<>();

    private DefaultTableModel modelSiswa;
    private DefaultTableModel modelAbsensi;
    private DefaultTableModel modelInput;
    private DefaultTableModel modelHapus;
    private DefaultTableModel modelBeranda;

    private JTable tabelSiswa;
    private JTable tabelAbsensi;
    private JTable tabelInput;
    private JTable tabelHapus;
    private JTable tabelBeranda;

    private JTextField cariSiswa;
    private JTextField cariAbsensi;
    private JTextField cariInput;
    private JTextField cariHapus;
    private JTextField txtNama;
    private JTextField txtKelas;

    private JButton btnCatat;
    private JLabel lblJumlahSiswa;
    private JLabel lblJumlahAbsensi;
    private JLabel lblNamaTerpilih;

    private final JLabel statSiswa = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel statAbsensi = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel statHadir = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel statIzin = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel statSakit = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel statAlpa = Tema.label("0", 26, Font.BOLD, Tema.TEXT);
    private final JLabel lblBerandaBaris = Tema.teksKecil("");

    private String statusDipilih = "HADIR";

    public AttendanceGUI() {
        this(null);
    }

    public AttendanceGUI(User user) {
        Tema.pasang();
        currentUser = user;

        setTitle(user == null ? "Sistem Absensi Siswa"
                : "Sistem Absensi Siswa - " + user.getUsername() + " (" + user.getRole() + ")");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1080, 680));
        setSize(1180, 740);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Tema.BG);
        root.add(buatSidebar(), BorderLayout.WEST);
        root.add(buatAreaKonten(), BorderLayout.CENTER);
        setContentPane(root);

        tampilkan("beranda");
        muatSemua();
    }

    // ------------------------------------------------------------- sidebar

    private JPanel buatSidebar() {
        JPanel side = new JPanel();
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBackground(Tema.SIDEBAR);
        side.setPreferredSize(new Dimension(250, 700));
        side.setBorder(new EmptyBorder(26, 16, 18, 16));

        JLabel brand = Tema.label("ABSENSI", 18, Font.BOLD, Color.WHITE);
        brand.setAlignmentX(LEFT_ALIGNMENT);
        JLabel brandSub = Tema.label("Sistem Absensi Siswa", 11, Font.PLAIN, Tema.SIDEBAR_MUTED);
        brandSub.setAlignmentX(LEFT_ALIGNMENT);

        side.add(brand);
        side.add(Box.createVerticalStrut(2));
        side.add(brandSub);
        side.add(Box.createVerticalStrut(28));

        String[][] menu = {
            { "beranda", "Beranda" },
            { "tambah", "Tambah Siswa" },
            { "siswa", "Lihat Siswa" },
            { "absensi", "Input Absensi" },
            { "data", "Data Absensi" },
            { "hapus", "Hapus Siswa" }
        };
        for (String[] m : menu) {
            Tema.NavItem item = new Tema.NavItem(m[1]);
            item.setAlignmentX(LEFT_ALIGNMENT);
            item.addActionListener(e -> tampilkan(m[0]));
            nav.put(m[0], item);
            side.add(item);
            side.add(Box.createVerticalStrut(4));
        }

        side.add(Box.createVerticalGlue());

        JPanel kartuUser = new JPanel();
        kartuUser.setLayout(new BoxLayout(kartuUser, BoxLayout.Y_AXIS));
        kartuUser.setBackground(new Color(0x18, 0x22, 0x36));
        kartuUser.setBorder(new EmptyBorder(14, 16, 14, 16));
        kartuUser.setAlignmentX(LEFT_ALIGNMENT);
        kartuUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 150));

        String namaUser = user_nama();
        JLabel lNama = Tema.label(namaUser, 13, Font.BOLD, Color.WHITE);
        lNama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lRole = Tema.label(currentUser == null ? "TAMU" : currentUser.getRole(), 11, Font.PLAIN,
                Tema.SIDEBAR_MUTED);
        lRole.setAlignmentX(LEFT_ALIGNMENT);

        JButton keluar = new JButton("Keluar");
        keluar.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        keluar.setForeground(new Color(0xF8, 0x7C, 0x7C));
        keluar.setContentAreaFilled(false);
        keluar.setBorderPainted(false);
        keluar.setFocusPainted(false);
        keluar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        keluar.setAlignmentX(LEFT_ALIGNMENT);
        keluar.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        kartuUser.add(lNama);
        kartuUser.add(Box.createVerticalStrut(2));
        kartuUser.add(lRole);
        kartuUser.add(Box.createVerticalStrut(10));
        kartuUser.add(keluar);
        side.add(kartuUser);
        return side;
    }

    private String user_nama() {
        return currentUser == null ? "Tamu" : currentUser.getUsername();
    }

    // ------------------------------------------------------------- konten

    private JPanel buatAreaKonten() {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(Tema.BG);
        area.setBorder(new EmptyBorder(20, 26, 22, 26));

        area.add(buatHeader(), BorderLayout.NORTH);

        konten.setBackground(Tema.BG);
        konten.add(buatHalamanBeranda(), "beranda");
        konten.add(buatHalamanTambah(), "tambah");
        konten.add(buatHalamanSiswa(), "siswa");
        konten.add(buatHalamanInput(), "absensi");
        konten.add(buatHalamanData(), "data");
        konten.add(buatHalamanHapus(), "hapus");
        area.add(konten, BorderLayout.CENTER);
        return area;
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.BG);
        header.setBorder(new EmptyBorder(0, 0, 16, 0));

        JPanel kiri = new JPanel(new GridLayout(2, 1, 0, 2));
        kiri.setOpaque(false);
        kiri.setPreferredSize(new Dimension(440, 56));
        kiri.add(lblHalaman);
        kiri.add(lblKetHalaman);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        kanan.setOpaque(false);
        JButton btnPreview = Tema.tombolGaris("Preview Laporan");
        JButton btnCetak = Tema.tombol("Cetak PDF");
        btnPreview.addActionListener(e -> tampilkanLaporan(false));
        btnCetak.addActionListener(e -> tampilkanLaporan(true));
        kanan.add(btnPreview);
        kanan.add(btnCetak);

        header.add(kiri, BorderLayout.WEST);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    private void tampilkan(String kunci) {
        kartuLayout.show(konten, kunci);
        nav.forEach((k, v) -> v.setAktif(k.equals(kunci)));
        switch (kunci) {
            case "beranda":
                lblHalaman.setText("Beranda");
                lblKetHalaman.setText("Ringkasan data siswa dan absensi");
                muatSemua();
                break;
            case "tambah":
                lblHalaman.setText("Tambah Siswa");
                lblKetHalaman.setText("Daftarkan siswa baru ke database");
                break;
            case "siswa":
                lblHalaman.setText("Lihat Siswa");
                lblKetHalaman.setText("Daftar seluruh siswa yang terdaftar");
                muatSiswa();
                break;
            case "absensi":
                lblHalaman.setText("Input Absensi");
                lblKetHalaman.setText("Pilih siswa, tentukan status, lalu simpan");
                muatSiswa();
                break;
            case "data":
                lblHalaman.setText("Data Absensi");
                lblKetHalaman.setText("Riwayat kehadiran dan cetak laporan");
                muatAbsensi();
                break;
            case "hapus":
                lblHalaman.setText("Hapus Siswa");
                lblKetHalaman.setText("Hapus siswa beserta seluruh absensinya");
                muatSiswa();
                break;
            default:
                break;
        }
    }

    // ------------------------------------------------------------- beranda

    private JPanel buatHalamanBeranda() {
        JPanel p = new JPanel(new BorderLayout(0, 16));
        p.setBackground(Tema.BG);

        JPanel statistik = new JPanel(new GridLayout(1, 5, 14, 0));
        statistik.setOpaque(false);
        statistik.add(kartuStat("TOTAL SISWA", statSiswa, Tema.ACCENT));
        statistik.add(kartuStat("HADIR", statHadir, Tema.SUCCESS));
        statistik.add(kartuStat("IZIN", statIzin, new Color(0x25, 0x63, 0xEB)));
        statistik.add(kartuStat("SAKIT", statSakit, new Color(0xF5, 0x9E, 0x0B)));
        statistik.add(kartuStat("ALPA", statAlpa, Tema.DANGER));

        Tema.Kartu kartuTabel = Tema.kartu(new BorderLayout(0, 12));
        JPanel judulKartu = new JPanel(new BorderLayout());
        judulKartu.setOpaque(false);
        judulKartu.add(Tema.label("Absensi terbaru", 14, Font.BOLD, Tema.TEXT), BorderLayout.WEST);
        JButton btnSemua = Tema.tombolGaris("Lihat semua");
        btnSemua.setPreferredSize(new Dimension(120, 34));
        btnSemua.addActionListener(e -> tampilkan("data"));
        judulKartu.add(btnSemua, BorderLayout.EAST);

        modelBeranda = modelBaru(new String[] { "Tanggal", "Nama Siswa", "Kelas", "Status" });
        tabelBeranda = new JTable(modelBeranda);
        Tema.gayaTabel(tabelBeranda);
        tabelBeranda.getColumnModel().getColumn(3).setCellRenderer(Tema.badgeStatus());

        kartuTabel.add(judulKartu, BorderLayout.NORTH);
        kartuTabel.add(bungkusScroll(tabelBeranda), BorderLayout.CENTER);
        kartuTabel.add(kakiTabel(lblBerandaBaris, "Maksimal 8 data terbaru"), BorderLayout.SOUTH);

        p.add(statistik, BorderLayout.NORTH);
        p.add(kartuTabel, BorderLayout.CENTER);
        return p;
    }

    private Tema.Kartu kartuStat(String judul, JLabel nilai, Color aksen) {
        Tema.Kartu k = Tema.kartu(new BorderLayout(0, 6));
        JPanel garis = new JPanel() {
            @Override
            protected void paintComponent(java.awt.Graphics g) {
                java.awt.Graphics2D g2 = (java.awt.Graphics2D) g.create();
                g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,
                        java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(aksen);
                g2.fillRoundRect(0, 2, 34, 4, 4, 4);
                g2.dispose();
            }
        };
        garis.setOpaque(false);
        garis.setPreferredSize(new Dimension(34, 12));

        JPanel isi = new JPanel(new BorderLayout(0, 2));
        isi.setOpaque(false);
        isi.add(Tema.label(judul, 11, Font.BOLD, Tema.MUTED), BorderLayout.NORTH);
        isi.add(nilai, BorderLayout.CENTER);

        k.add(garis, BorderLayout.NORTH);
        k.add(isi, BorderLayout.CENTER);
        return k;
    }

    // -------------------------------------------------------------- tambah

    private JPanel buatHalamanTambah() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.BG);

        Tema.Kartu kartu = Tema.kartu();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBorder(new EmptyBorder(24, 26, 26, 26));

        JLabel judul = Tema.label("Data siswa baru", 15, Font.BOLD, Tema.TEXT);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ket = Tema.label("Nama dan kelas akan disimpan ke tabel students.", 12, Font.PLAIN, Tema.MUTED);
        ket.setAlignmentX(LEFT_ALIGNMENT);

        txtNama = Tema.field("Nama lengkap siswa");
        txtNama.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtNama.setAlignmentX(LEFT_ALIGNMENT);
        txtKelas = Tema.field("Contoh: 4IA24");
        txtKelas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtKelas.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lNama = Tema.labelField("NAMA SISWA");
        lNama.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lKelas = Tema.labelField("KELAS");
        lKelas.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnSimpan = Tema.tombol("Simpan Siswa");
        btnSimpan.setAlignmentX(LEFT_ALIGNMENT);
        btnSimpan.addActionListener(e -> simpanSiswa());

        kartu.add(judul);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(ket);
        kartu.add(Box.createVerticalStrut(22));
        kartu.add(lNama);
        kartu.add(txtNama);
        kartu.add(Box.createVerticalStrut(16));
        kartu.add(lKelas);
        kartu.add(txtKelas);
        kartu.add(Box.createVerticalStrut(24));
        kartu.add(btnSimpan);

        kartu.setPreferredSize(new Dimension(470, 330));

        Tema.Kartu panduan = Tema.kartu();
        panduan.setLayout(new BoxLayout(panduan, BoxLayout.Y_AXIS));
        panduan.setBorder(new EmptyBorder(24, 26, 26, 26));

        JLabel judulPanduan = Tema.label("Panduan singkat", 15, Font.BOLD, Tema.TEXT);
        judulPanduan.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ketPanduan = Tema.label("Tiga langkah supaya data siswa rapi.", 12, Font.PLAIN, Tema.MUTED);
        ketPanduan.setAlignmentX(LEFT_ALIGNMENT);

        panduan.add(judulPanduan);
        panduan.add(Box.createVerticalStrut(4));
        panduan.add(ketPanduan);
        panduan.add(Box.createVerticalStrut(18));

        String[][] langkah = {
            { "1", "Isi nama lengkap siswa." },
            { "2", "Tulis kelas singkat, contoh 4IA24." },
            { "3", "Siswa bisa dipilih di Input Absensi." }
        };
        for (String[] l : langkah) {
            JPanel baris = new JPanel(new BorderLayout(10, 0));
            baris.setOpaque(false);
            baris.setAlignmentX(LEFT_ALIGNMENT);
            baris.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            JLabel nomor = Tema.label(l[0], 11, Font.BOLD, Tema.ACCENT);
            nomor.setHorizontalAlignment(SwingConstants.CENTER);
            nomor.setPreferredSize(new Dimension(22, 22));
            nomor.setOpaque(true);
            nomor.setBackground(Tema.ACCENT_SOFT);
            JLabel teks = Tema.label("<html>" + l[1] + "</html>", 12, Font.PLAIN, Tema.TEXT);
            baris.add(nomor, BorderLayout.WEST);
            baris.add(teks, BorderLayout.CENTER);
            panduan.add(baris);
            panduan.add(Box.createVerticalStrut(10));
        }

        panduan.add(Box.createVerticalGlue());
        JLabel catatan = Tema.label("Tersimpan permanen di absensi_db.",
                11, Font.PLAIN, Tema.MUTED);
        catatan.setAlignmentX(LEFT_ALIGNMENT);
        panduan.add(catatan);

        JPanel sebaris = new JPanel(new BorderLayout(16, 0));
        sebaris.setOpaque(false);
        sebaris.setPreferredSize(new Dimension(0, 340));
        sebaris.add(kartu, BorderLayout.WEST);
        sebaris.add(panduan, BorderLayout.CENTER);

        JPanel atas = new JPanel(new BorderLayout());
        atas.setOpaque(false);
        atas.add(sebaris, BorderLayout.NORTH);
        p.add(atas, BorderLayout.NORTH);
        return p;
    }

    // ---------------------------------------------------------------- siswa

    private JPanel buatHalamanSiswa() {
        Tema.Kartu kartu = Tema.kartu(new BorderLayout(0, 12));

        cariSiswa = Tema.field("Cari nama atau kelas...");
        cariSiswa.setPreferredSize(new Dimension(260, 36));
        JButton btnRefresh = Tema.tombolGaris("Refresh");
        btnRefresh.setPreferredSize(new Dimension(110, 36));
        btnRefresh.addActionListener(e -> muatSiswa());

        lblJumlahSiswa = Tema.teksKecil("0 siswa");

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(cariSiswa);
        kiri.add(btnRefresh);
        toolbar.add(kiri, BorderLayout.WEST);

        modelSiswa = modelBaru(new String[] { "ID", "Nama Siswa", "Kelas" });
        tabelSiswa = new JTable(modelSiswa);
        Tema.gayaTabel(tabelSiswa);
        aturKolom(tabelSiswa, 80, 380, 170);
        pasangCari(cariSiswa, tabelSiswa);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(bungkusScroll(tabelSiswa), BorderLayout.CENTER);
        kartu.add(kakiTabel(lblJumlahSiswa, "Sumber data: MySQL absensi_db"), BorderLayout.SOUTH);
        return halaman(kartu);
    }

    // ---------------------------------------------------------------- input

    private JPanel buatHalamanInput() {
        JPanel p = new JPanel(new BorderLayout(16, 0));
        p.setBackground(Tema.BG);

        Tema.Kartu kartuKiri = Tema.kartu(new BorderLayout(0, 12));
        cariInput = Tema.field("Cari siswa...");
        cariInput.setPreferredSize(new Dimension(220, 36));
        JPanel toolKiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolKiri.setOpaque(false);
        toolKiri.add(cariInput);
        JButton btnRefresh = Tema.tombolGaris("Refresh");
        btnRefresh.setPreferredSize(new Dimension(100, 36));
        btnRefresh.addActionListener(e -> muatSiswa());
        toolKiri.add(btnRefresh);

        modelInput = modelBaru(new String[] { "ID", "Nama Siswa", "Kelas" });
        tabelInput = new JTable(modelInput);
        Tema.gayaTabel(tabelInput);
        tabelInput.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        aturKolom(tabelInput, 70, 240, 110);
        tabelInput.getSelectionModel().addListSelectionListener(e -> perbaruiPilihanSiswa());
        pasangCari(cariInput, tabelInput);

        kartuKiri.add(toolKiri, BorderLayout.NORTH);
        kartuKiri.add(bungkusScroll(tabelInput), BorderLayout.CENTER);

        Tema.Kartu kartuKanan = Tema.kartu();
        kartuKanan.setLayout(new BoxLayout(kartuKanan, BoxLayout.Y_AXIS));
        kartuKanan.setPreferredSize(new Dimension(330, 400));

        JLabel judul = Tema.label("Status kehadiran", 15, Font.BOLD, Tema.TEXT);
        judul.setAlignmentX(LEFT_ALIGNMENT);
        JLabel ket = Tema.label("Pilih satu status untuk siswa terpilih.", 12, Font.PLAIN, Tema.MUTED);
        ket.setAlignmentX(LEFT_ALIGNMENT);

        lblNamaTerpilih = Tema.label("Belum ada siswa dipilih", 13, Font.BOLD, Tema.ACCENT);
        lblNamaTerpilih.setAlignmentX(LEFT_ALIGNMENT);

        ButtonGroup grup = new ButtonGroup();
        JPanel chips = new JPanel(new GridLayout(2, 2, 8, 8));
        chips.setOpaque(false);
        chips.setMaximumSize(new Dimension(Integer.MAX_VALUE, 92));
        chips.setAlignmentX(LEFT_ALIGNMENT);

        JToggleButton cHadir = chip("HADIR", Tema.SUCCESS);
        JToggleButton cIzin = chip("IZIN", Tema.INFO);
        JToggleButton cSakit = chip("SAKIT", Tema.WARN);
        JToggleButton cAlpa = chip("ALPA", Tema.DANGER);
        grup.add(cHadir);
        grup.add(cIzin);
        grup.add(cSakit);
        grup.add(cAlpa);
        cHadir.setSelected(true);
        chips.add(cHadir);
        chips.add(cIzin);
        chips.add(cSakit);
        chips.add(cAlpa);

        btnCatat = Tema.tombol("Catat Absensi");
        btnCatat.setAlignmentX(LEFT_ALIGNMENT);
        btnCatat.setEnabled(false);
        btnCatat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnCatat.addActionListener(e -> catatAbsensi());

        kartuKanan.add(judul);
        kartuKanan.add(Box.createVerticalStrut(4));
        kartuKanan.add(ket);
        kartuKanan.add(Box.createVerticalStrut(18));
        kartuKanan.add(lblNamaTerpilih);
        kartuKanan.add(Box.createVerticalStrut(14));
        kartuKanan.add(chips);
        kartuKanan.add(Box.createVerticalStrut(20));
        kartuKanan.add(btnCatat);
        kartuKanan.add(Box.createVerticalGlue());

        p.add(kartuKiri, BorderLayout.CENTER);
        p.add(kartuKanan, BorderLayout.EAST);
        return p;
    }

    private JToggleButton chip(String status, Color warna) {
        JToggleButton b = new JToggleButton(status);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBackground(Color.WHITE);
        b.setForeground(warna);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(warna.getRed(), warna.getGreen(), warna.getBlue(), 90), 1, true),
                new EmptyBorder(8, 10, 8, 10)));
        b.putClientProperty("JButton.buttonType", "roundRect");
        b.addItemListener(e -> {
            boolean on = b.isSelected();
            b.setBackground(on ? warna : Color.WHITE);
            b.setForeground(on ? Color.WHITE : warna);
            if (on) {
                statusDipilih = status;
            }
        });
        return b;
    }

    // ----------------------------------------------------------------- data

    private JPanel buatHalamanData() {
        Tema.Kartu kartu = Tema.kartu(new BorderLayout(0, 12));

        cariAbsensi = Tema.field("Cari nama siswa atau status...");
        cariAbsensi.setPreferredSize(new Dimension(260, 36));
        JButton btnRefresh = Tema.tombolGaris("Refresh");
        btnRefresh.setPreferredSize(new Dimension(110, 36));
        btnRefresh.addActionListener(e -> muatAbsensi());
        lblJumlahAbsensi = Tema.teksKecil("0 baris");

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(cariAbsensi);
        kiri.add(btnRefresh);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(kiri, BorderLayout.WEST);

        modelAbsensi = modelBaru(new String[] { "Tanggal", "Nama Siswa", "Kelas", "Jam Masuk", "Status" });
        tabelAbsensi = new JTable(modelAbsensi);
        Tema.gayaTabel(tabelAbsensi);
        tabelAbsensi.getColumnModel().getColumn(4).setCellRenderer(Tema.badgeStatus());
        aturKolom(tabelAbsensi, 130, 300, 130, 120, 130);
        pasangCari(cariAbsensi, tabelAbsensi);

        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(bungkusScroll(tabelAbsensi), BorderLayout.CENTER);
        kartu.add(kakiTabel(lblJumlahAbsensi, "Diurutkan dari tanggal terbaru"), BorderLayout.SOUTH);
        return halaman(kartu);
    }

    // ---------------------------------------------------------------- hapus

    private JPanel buatHalamanHapus() {
        Tema.Kartu kartu = Tema.kartu(new BorderLayout(0, 12));

        cariHapus = Tema.field("Cari siswa yang akan dihapus...");
        cariHapus.setPreferredSize(new Dimension(260, 36));
        JButton btnRefresh = Tema.tombolGaris("Refresh");
        btnRefresh.setPreferredSize(new Dimension(110, 36));
        btnRefresh.addActionListener(e -> muatSiswa());
        JButton btnHapus = Tema.tombolHapus("Hapus Siswa");
        btnHapus.setPreferredSize(new Dimension(140, 36));
        btnHapus.addActionListener(e -> hapusSiswa());

        JPanel kiri = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        kiri.setOpaque(false);
        kiri.add(cariHapus);
        kiri.add(btnRefresh);

        JPanel kanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        kanan.setOpaque(false);
        kanan.add(btnHapus);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);
        toolbar.add(kiri, BorderLayout.WEST);
        toolbar.add(kanan, BorderLayout.EAST);

        modelHapus = modelBaru(new String[] { "ID", "Nama Siswa", "Kelas" });
        tabelHapus = new JTable(modelHapus);
        Tema.gayaTabel(tabelHapus);
        tabelHapus.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        aturKolom(tabelHapus, 80, 380, 170);
        pasangCari(cariHapus, tabelHapus);

        JLabel lblInfo = Tema.teksKecil("Pilih satu siswa, lalu tekan Hapus Siswa.");
        kartu.add(toolbar, BorderLayout.NORTH);
        kartu.add(bungkusScroll(tabelHapus), BorderLayout.CENTER);
        kartu.add(kakiTabel(lblInfo, "Absensi terkait ikut terhapus"), BorderLayout.SOUTH);
        return halaman(kartu);
    }

    // --------------------------------------------------------------- util UI

    private JPanel halaman(Tema.Kartu kartu) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Tema.BG);
        p.setBorder(new EmptyBorder(16, 0, 0, 0));
        p.add(kartu, BorderLayout.CENTER);
        return p;
    }

    private void aturKolom(JTable tabel, int... lebar) {
        for (int i = 0; i < lebar.length && i < tabel.getColumnCount(); i++) {
            tabel.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    private JPanel kakiTabel(JLabel kiri, String kanan) {
        JPanel f = new JPanel(new BorderLayout(12, 0));
        f.setOpaque(false);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Tema.BORDER),
                new EmptyBorder(10, 2, 0, 2)));
        f.add(kiri, BorderLayout.WEST);
        f.add(Tema.teksKecil(kanan), BorderLayout.EAST);
        return f;
    }

    private JScrollPane bungkusScroll(JTable tabel) {
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createLineBorder(Tema.BORDER));
        sp.getViewport().setBackground(Color.WHITE);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.putClientProperty("JScrollPane.smoothScrolling", true);
        return sp;
    }

    private DefaultTableModel modelBaru(String[] kolom) {
        return new DefaultTableModel(new Object[][] {}, kolom) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private void pasangCari(JTextField field, JTable tabel) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            private void terapkanFilter() {
                String q = field.getText().trim();
                if (tabel.getRowSorter() instanceof TableRowSorter) {
                    TableRowSorter<?> sorter = (TableRowSorter<?>) tabel.getRowSorter();
                    sorter.setRowFilter(q.isEmpty() ? null
                            : RowFilter.regexFilter("(?i)" + Pattern.quote(q)));
                }
            }
        });
    }

    // ------------------------------------------------------------ aksi data

    private void simpanSiswa() {
        String nama = txtNama.getText().trim();
        String kelas = txtKelas.getText().trim();
        if (nama.isEmpty() || kelas.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama dan kelas harus diisi!",
                    "Data belum lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            service.addStudent(nama, kelas);
            txtNama.setText("");
            txtKelas.setText("");
            txtNama.requestFocusInWindow();
            muatSiswa();
            JOptionPane.showMessageDialog(this, "Siswa \"" + nama + "\" berhasil ditambahkan.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void catatAbsensi() {
        int baris = tabelInput.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih siswa pada tabel terlebih dahulu.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelBaris = tabelInput.convertRowIndexToModel(baris);
        int id = Integer.parseInt(modelInput.getValueAt(modelBaris, 0).toString());
        String nama = modelInput.getValueAt(modelBaris, 1).toString();
        try {
            service.recordAttendance(id, statusDipilih);
            muatAbsensi();
            JOptionPane.showMessageDialog(this,
                    "Absensi \"" + nama + "\" tercatat sebagai " + statusDipilih + ".",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mencatat absensi: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void hapusSiswa() {
        int baris = tabelHapus.getSelectedRow();
        if (baris < 0) {
            JOptionPane.showMessageDialog(this, "Pilih siswa yang mau dihapus dulu.",
                    "Belum ada pilihan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelBaris = tabelHapus.convertRowIndexToModel(baris);
        int id = Integer.parseInt(modelHapus.getValueAt(modelBaris, 0).toString());
        String nama = modelHapus.getValueAt(modelBaris, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
                "Hapus siswa \"" + nama + "\" beserta seluruh absensinya?",
                "Konfirmasi hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            attendanceDAO.deleteByStudentId(id);
            studentDAO.deleteStudent(id);
            muatSiswa();
            muatAbsensi();
            JOptionPane.showMessageDialog(this, "Siswa \"" + nama + "\" berhasil dihapus.",
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void perbaruiPilihanSiswa() {
        int baris = tabelInput.getSelectedRow();
        if (baris < 0) {
            lblNamaTerpilih.setText("Belum ada siswa dipilih");
            btnCatat.setEnabled(false);
            return;
        }
        int modelBaris = tabelInput.convertRowIndexToModel(baris);
        String nama = String.valueOf(modelInput.getValueAt(modelBaris, 1));
        String kelas = String.valueOf(modelInput.getValueAt(modelBaris, 2));
        lblNamaTerpilih.setText(nama + " \u00b7 " + kelas);
        btnCatat.setEnabled(true);
    }

    private void tampilkanLaporan(boolean kePdf) {
        try {
            if (!kePdf) {
                reportService.showPreview();
                return;
            }
            javax.swing.JFileChooser chooser = new javax.swing.JFileChooser();
            chooser.setDialogTitle("Simpan Laporan PDF");
            chooser.setSelectedFile(ReportService.defaultPdfFile());
            if (chooser.showSaveDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
                return;
            }
            java.io.File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new java.io.File(file.getAbsolutePath() + ".pdf");
            }
            reportService.exportPdf(file);
            JOptionPane.showMessageDialog(this, "Laporan tersimpan:\n" + file.getAbsolutePath(),
                    "Berhasil", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal membuat laporan:\n" + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ------------------------------------------------------------ muat data

    private void muatSemua() {
        muatSiswa();
        muatAbsensi();
    }

    private void muatSiswa() {
        if (modelSiswa == null) {
            return;
        }
        List<Student> semua = service.getAllStudents();
        for (DefaultTableModel m : new DefaultTableModel[] { modelSiswa, modelInput, modelHapus }) {
            m.setRowCount(0);
            for (Student s : semua) {
                m.addRow(new Object[] { s.getStudentId(), s.getName(), s.getClassName() });
            }
        }
        if (lblJumlahSiswa != null) {
            lblJumlahSiswa.setText(semua.size() + " siswa");
        }
        statSiswa.setText(String.valueOf(semua.size()));
    }

    private void muatAbsensi() {
        if (modelAbsensi == null) {
            return;
        }
        List<Attendance> semua = attendanceDAO.getAllAttendances();
        modelAbsensi.setRowCount(0);
        if (modelBeranda != null) {
            modelBeranda.setRowCount(0);
        }
        int hadir = 0;
        int izin = 0;
        int sakit = 0;
        int alpa = 0;
        for (Attendance a : semua) {
            Student s = studentDAO.getStudentById(a.getStudentId());
            String nama = s != null ? s.getName() : "Unknown";
            String kelas = s != null ? s.getClassName() : "-";
            String tanggal = a.getDate() == null ? "-" : a.getDate().format(FMT_TGL);
            String jam = a.getTimeIn() == null ? "-" : a.getTimeIn().toString();
            modelAbsensi.addRow(new Object[] { tanggal, nama, kelas, jam, a.getStatus() });
            if ("HADIR".equalsIgnoreCase(a.getStatus())) {
                hadir++;
            }
            if ("IZIN".equalsIgnoreCase(a.getStatus())) {
                izin++;
            }
            if ("SAKIT".equalsIgnoreCase(a.getStatus())) {
                sakit++;
            }
            if ("ALPA".equalsIgnoreCase(a.getStatus())) {
                alpa++;
            }
        }
        if (modelBeranda != null) {
            int batas = Math.min(8, modelAbsensi.getRowCount());
            for (int i = modelAbsensi.getRowCount() - 1; i >= modelAbsensi.getRowCount() - batas; i--) {
                modelBeranda.addRow(new Object[] {
                    modelAbsensi.getValueAt(i, 0),
                    modelAbsensi.getValueAt(i, 1),
                    modelAbsensi.getValueAt(i, 2),
                    modelAbsensi.getValueAt(i, 4)
                });
            }
        }
        if (lblJumlahAbsensi != null) {
            lblJumlahAbsensi.setText(semua.size() + " baris");
        }
        statAbsensi.setText(String.valueOf(semua.size()));
        statHadir.setText(String.valueOf(hadir));
        statIzin.setText(String.valueOf(izin));
        statSakit.setText(String.valueOf(sakit));
        statAlpa.setText(String.valueOf(alpa));
        lblBerandaBaris.setText(semua.size() + " baris absensi tersimpan");
    }

}
