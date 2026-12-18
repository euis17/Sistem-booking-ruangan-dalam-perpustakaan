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
import java.util.List;

public class BookingRuanganService {

    public void validasiBuatBooking(
            RuanganPerpus ruangan,
            Mahasiswa peminjam,
            PetugasPerpus petugas,
            LocalDate tanggalBooking,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            int jumlahPeserta,
            List<BookingRuangan> bookingTerdaftar
    ) {
        if (ruangan == null) {
            throw new BookingException("Ruangan tidak ditemukan.");
        }
        if (!ruangan.isAktif()) {
            throw new BookingException("Ruangan " + ruangan.getKodeRuangan() + " sedang tidak aktif.");
        }
        if (peminjam == null) {
            throw new BookingException("Data mahasiswa peminjam tidak ditemukan.");
        }
        if (petugas != null && !petugas.isAktif()) {
            throw new BookingException("Petugas " + petugas.getKodePetugas() + " sedang tidak aktif.");
        }
        if (tanggalBooking == null || jamMulai == null || jamSelesai == null) {
            throw new BookingException("Tanggal, jam mulai, dan jam selesai wajib diisi.");
        }
        if (!jamSelesai.isAfter(jamMulai)) {
            throw new BookingException("Jam selesai harus lebih besar dari jam mulai.");
        }
        if (jumlahPeserta <= 0) {
            throw new BookingException("Jumlah peserta harus lebih dari 0.");
        }
        if (jumlahPeserta > ruangan.getKapasitas()) {
            throw new BookingException(
                    "Jumlah peserta (" + jumlahPeserta + ") melebihi kapasitas ruangan (" + ruangan.getKapasitas() + ")."
            );
        }

        if (bookingTerdaftar != null) {
            for (BookingRuangan existing : bookingTerdaftar) {
                if (existing == null || !existing.isAktif()) {
                    continue;
                }
                if (!ruangan.getKodeRuangan().equals(existing.getKodeRuangan())) {
                    continue;
                }
                if (!tanggalBooking.equals(existing.getTanggalBooking())) {
                    continue;
                }
                if (apakahBertabrakan(jamMulai, jamSelesai, existing.getJamMulai(), existing.getJamSelesai())) {
                    throw new BookingException(
                            "Jadwal bentrok dengan booking #" + existing.getIdBooking()
                            + " (" + existing.getJamMulai() + "-" + existing.getJamSelesai() + ")."
                    );
                }
            }
        }
    }

    public boolean apakahBertabrakan(
            LocalTime mulaiA,
            LocalTime selesaiA,
            LocalTime mulaiB,
            LocalTime selesaiB
    ) {
        return mulaiA.isBefore(selesaiB) && selesaiA.isAfter(mulaiB);
    }

    public void ubahStatusBooking(BookingRuangan booking, StatusBooking statusBaru) {
        if (booking == null) {
            throw new BookingException("Data booking tidak ditemukan.");
        }
        if (statusBaru == null) {
            throw new BookingException("Status tujuan tidak boleh kosong.");
        }
        try {
            booking.ubahStatus(statusBaru);
        } catch (IllegalStateException ex) {
            throw new BookingException(ex.getMessage(), ex);
        }
    }
}
