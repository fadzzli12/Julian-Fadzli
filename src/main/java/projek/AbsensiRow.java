package projek;

import java.time.LocalDate;

/**
 * Satu baris data untuk laporan JasperReports.
 * Getter-nya dipakai report sebagai $F{nama}, $F{kelas}, dst.
 */
public class AbsensiRow {

    private final Integer no;
    private final String nama;
    private final String kelas;
    private final String tanggal;
    private final String jamMasuk;
    private final String status;
    private final LocalDate tanggalAsli;

    public AbsensiRow(Integer no, String nama, String kelas, String tanggal,
                      String jamMasuk, String status, LocalDate tanggalAsli) {
        this.no = no;
        this.nama = nama;
        this.kelas = kelas;
        this.tanggal = tanggal;
        this.jamMasuk = jamMasuk;
        this.status = status;
        this.tanggalAsli = tanggalAsli;
    }

    public Integer getNo() {
        return no;
    }

    public String getNama() {
        return nama;
    }

    public String getKelas() {
        return kelas;
    }

    public String getTanggal() {
        return tanggal;
    }

    public String getJamMasuk() {
        return jamMasuk;
    }

    public String getStatus() {
        return status;
    }

    /** Dipakai internal untuk hitung periode, tidak dipakai di jrxml. */
    public LocalDate getTanggalAsli() {
        return tanggalAsli;
    }
}
