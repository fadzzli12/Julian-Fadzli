package projek;

import java.io.File;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * Pembuat laporan absensi dengan JasperReports.
 * Desain report: src/main/resources/reports/laporan_absensi.jrxml
 */
@Service
public class ReportService {

    private static final String JRXML = "/reports/laporan_absensi.jrxml";
    private static final DateTimeFormatter TGL = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private final AttendanceDAO attendanceDAO;
    private final StudentDAO studentDAO;

    @Autowired
    public ReportService(AttendanceDAO attendanceDAO, StudentDAO studentDAO) {
        this.attendanceDAO = attendanceDAO;
        this.studentDAO = studentDAO;
    }

    /** Ambil data absensi dari DB lalu ubah jadi baris siap-cetak. */
    public List<AbsensiRow> buildRows() {
        List<Attendance> data = new ArrayList<>(attendanceDAO.getAllAttendances());
        data.sort(Comparator.comparing(Attendance::getDate,
                Comparator.nullsLast(Comparator.naturalOrder())));

        List<AbsensiRow> rows = new ArrayList<>();
        int no = 1;
        for (Attendance a : data) {
            Student s = studentDAO.getStudentById(a.getStudentId());
            String nama = (s == null) ? "(siswa terhapus)" : s.getName();
            String kelas = (s == null) ? "-" : s.getClassName();
            String tanggal = (a.getDate() == null) ? "-" : a.getDate().format(TGL);
            String jam = (a.getTimeIn() == null) ? "-" : a.getTimeIn().format(JAM);
            rows.add(new AbsensiRow(no++, nama, kelas, tanggal, jam,
                    a.getStatus(), a.getDate()));
        }
        return rows;
    }

    /** Isi report (compile jrxml + fill dengan data). */
    public JasperPrint fill() throws JRException {
        List<AbsensiRow> rows = buildRows();

        Map<String, Object> params = new HashMap<>();
        params.put("judul", "LAPORAN ABSENSI SISWA");
        params.put("periode", periode(rows));
        params.put("dicetak", LocalDateTime.now().format(STAMP));

        InputStream jrxml = ReportService.class.getResourceAsStream(JRXML);
        if (jrxml == null) {
            throw new JRException("Desain report tidak ditemukan di classpath: " + JRXML);
        }
        JasperReport report = JasperCompileManager.compileReport(jrxml);
        return JasperFillManager.fillReport(report, params, new JRBeanCollectionDataSource(rows));
    }

    /** Simpan laporan sebagai PDF. */
    public File exportPdf(File target) throws JRException {
        JasperPrint print = fill();
        JasperExportManager.exportReportToPdfFile(print, target.getAbsolutePath());
        return target;
    }

    /** Tampilkan preview di window JasperViewer. */
    public JasperPrint showPreview() throws JRException {
        JasperPrint print = fill();
        JasperViewer viewer = new JasperViewer(print, false);
        viewer.setTitle("Laporan Absensi Siswa");
        viewer.setVisible(true);
        return print;
    }

    /** Nama file PDF default: folder Dokumen milik user (OneDrive\Dokumen kalau ada). */
    public static File defaultPdfFile() {
        String home = System.getProperty("user.home");
        File dir = null;
        String oneDrive = System.getenv("OneDrive");
        if (oneDrive != null && !oneDrive.isBlank()) {
            File od = new File(oneDrive, "Dokumen");
            if (od.isDirectory()) {
                dir = od;
            }
        }
        if (dir == null) {
            File dok = new File(home, "Dokumen");
            dir = dok.isDirectory() ? dok : new File(home, "Documents");
        }
        if (!dir.isDirectory()) {
            dir = new File(home);
        }
        return new File(dir, "Laporan_Absensi_" + LocalDate.now() + ".pdf");
    }

    private String periode(List<AbsensiRow> rows) {
        if (rows.isEmpty()) {
            return "Tidak ada data absensi";
        }
        LocalDate min = rows.stream().map(AbsensiRow::getTanggalAsli)
                .filter(d -> d != null).min(Comparator.naturalOrder()).orElse(null);
        LocalDate max = rows.stream().map(AbsensiRow::getTanggalAsli)
                .filter(d -> d != null).max(Comparator.naturalOrder()).orElse(null);
        if (min == null || max == null) {
            return "Periode: -";
        }
        if (min.equals(max)) {
            return "Periode: " + min.format(TGL);
        }
        return "Periode: " + min.format(TGL) + " s/d " + max.format(TGL);
    }
}
