/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ASUS
 */
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public class BookingRuangan {
    private int idBooking;
    private String kodeRuangan;
    private String nimPeminjam;
    private Integer idPetugas;
    private LocalDate tanggalBooking;
    private LocalTime jamMulai;
    private LocalTime jamSelesai;
    private int jumlahPeserta;
    private String keperluan;
    private StatusBooking statusBooking;

    public BookingRuangan() {
        this.statusBooking = StatusBooking.TERBOOKING;
    }

    public BookingRuangan(
            int idBooking,
            String kodeRuangan,
            String nimPeminjam,
            Integer idPetugas,
            LocalDate tanggalBooking,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            int jumlahPeserta,
            String keperluan,
            StatusBooking statusBooking
    ) {
        this.idBooking = idBooking;
        setKodeRuangan(kodeRuangan);
        setNimPeminjam(nimPeminjam);
        this.idPetugas = idPetugas;
        setTanggalBooking(tanggalBooking);
        setJamMulai(jamMulai);
        setJamSelesai(jamSelesai);
        validasiRentangJam();
        setJumlahPeserta(jumlahPeserta);
        setKeperluan(keperluan);
        this.statusBooking = (statusBooking == null) ? StatusBooking.TERBOOKING : statusBooking;
    }

    private void validasiRentangJam() {
        if (jamMulai != null && jamSelesai != null && !jamSelesai.isAfter(jamMulai)) {
            throw new IllegalArgumentException("Jam selesai harus lebih besar dari jam mulai.");
        }
    }

    public int getIdBooking() {
        return idBooking;
    }

    public void setIdBooking(int idBooking) {
        this.idBooking = idBooking;
    }

    public String getKodeRuangan() {
        return kodeRuangan;
    }

    public void setKodeRuangan(String kodeRuangan) {
        if (kodeRuangan == null || kodeRuangan.isBlank()) {
            throw new IllegalArgumentException("Kode ruangan tidak boleh kosong.");
        }
        this.kodeRuangan = kodeRuangan.trim();
    }

    public String getNimPeminjam() {
        return nimPeminjam;
    }

    public void setNimPeminjam(String nimPeminjam) {
        if (nimPeminjam == null || nimPeminjam.isBlank()) {
            throw new IllegalArgumentException("NIM peminjam tidak boleh kosong.");
        }
        this.nimPeminjam = nimPeminjam.trim();
    }

    public Integer getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(Integer idPetugas) {
        this.idPetugas = idPetugas;
    }

    public LocalDate getTanggalBooking() {
        return tanggalBooking;
    }

    public void setTanggalBooking(LocalDate tanggalBooking) {
        if (tanggalBooking == null) {
            throw new IllegalArgumentException("Tanggal booking tidak boleh kosong.");
        }
        this.tanggalBooking = tanggalBooking;
    }

    public LocalTime getJamMulai() {
        return jamMulai;
    }

    public void setJamMulai(LocalTime jamMulai) {
        if (jamMulai == null) {
            throw new IllegalArgumentException("Jam mulai tidak boleh kosong.");
        }
        this.jamMulai = jamMulai;
        validasiRentangJam();
    }

    public LocalTime getJamSelesai() {
        return jamSelesai;
    }

    public void setJamSelesai(LocalTime jamSelesai) {
        if (jamSelesai == null) {
            throw new IllegalArgumentException("Jam selesai tidak boleh kosong.");
        }
        this.jamSelesai = jamSelesai;
        validasiRentangJam();
    }

    public int getJumlahPeserta() {
        return jumlahPeserta;
    }

    public void setJumlahPeserta(int jumlahPeserta) {
        if (jumlahPeserta <= 0) {
            throw new IllegalArgumentException("Jumlah peserta harus lebih dari 0.");
        }
        this.jumlahPeserta = jumlahPeserta;
    }

    public String getKeperluan() {
        return keperluan;
    }

    public void setKeperluan(String keperluan) {
        if (keperluan == null || keperluan.isBlank()) {
            throw new IllegalArgumentException("Keperluan booking tidak boleh kosong.");
        }
        this.keperluan = keperluan.trim();
    }

    public StatusBooking getStatusBooking() {
        return statusBooking;
    }

    public void setStatusBooking(StatusBooking statusBooking) {
        if (statusBooking == null) {
            throw new IllegalArgumentException("Status booking tidak boleh kosong.");
        }
        this.statusBooking = statusBooking;
    }

    public void ubahStatus(StatusBooking tujuan) {
        if (this.statusBooking == null) {
            this.statusBooking = StatusBooking.TERBOOKING;
        }
        if (!this.statusBooking.bisaTransisiKe(tujuan)) {
            throw new IllegalStateException(
                    "Transisi status tidak valid dari " + this.statusBooking + " ke " + tujuan
            );
        }
        this.statusBooking = tujuan;
    }

    public boolean isAktif() {
        return statusBooking == StatusBooking.TERBOOKING || statusBooking == StatusBooking.SEDANG_DIPAKAI;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BookingRuangan that)) return false;
        return idBooking > 0 && idBooking == that.idBooking;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idBooking);
    }

    @Override
    public String toString() {
        return "BookingRuangan{" +
                "idBooking=" + idBooking +
                ", kodeRuangan='" + kodeRuangan + '\'' +
                ", nimPeminjam='" + nimPeminjam + '\'' +
                ", idPetugas=" + idPetugas +
                ", tanggalBooking=" + tanggalBooking +
                ", jamMulai=" + jamMulai +
                ", jamSelesai=" + jamSelesai +
                ", jumlahPeserta=" + jumlahPeserta +
                ", keperluan='" + keperluan + '\'' +
                ", statusBooking=" + statusBooking +
                '}';
    }
}