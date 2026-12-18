/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

/**
 *
 * @author ASUS
 */
import dao.BookingRuanganDao;
import dao.MahasiswaDao;
import dao.PetugasPerpusDao;
import dao.RuanganPerpusDao;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import model.BookingException;
import model.BookingRuangan;
import model.BookingRuanganService;
import model.Mahasiswa;
import model.PetugasPerpus;
import model.RuanganPerpus;
import model.StatusBooking;

public class BookingController {
    private final RuanganPerpusDao ruanganDao;
    private final MahasiswaDao mahasiswaDao;
    private final PetugasPerpusDao petugasDao;
    private final BookingRuanganDao bookingDao;
    private final BookingRuanganService bookingService;

    public BookingController(
            RuanganPerpusDao ruanganDao,
            MahasiswaDao mahasiswaDao,
            PetugasPerpusDao petugasDao,
            BookingRuanganDao bookingDao,
            BookingRuanganService bookingService
    ) {
        if (ruanganDao == null || mahasiswaDao == null || petugasDao == null
                || bookingDao == null || bookingService == null) {
            throw new IllegalArgumentException("Semua dependensi DAO dan Service wajib diisi.");
        }
        this.ruanganDao = ruanganDao;
        this.mahasiswaDao = mahasiswaDao;
        this.petugasDao = petugasDao;
        this.bookingDao = bookingDao;
        this.bookingService = bookingService;
    }

    public RuanganPerpus tambahRuangan(RuanganPerpus ruangan) {
        if (ruangan == null) {
            throw new BookingException("Data ruangan tidak boleh kosong.");
        }
        if (ruanganDao.cariByKode(ruangan.getKodeRuangan()).isPresent()) {
            throw new BookingException("Kode ruangan " + ruangan.getKodeRuangan() + " sudah terdaftar.");
        }
        return ruanganDao.simpan(ruangan);
    }

    public List<RuanganPerpus> daftarRuangan(boolean hanyaAktif) {
        return hanyaAktif ? ruanganDao.tampilkanAktif() : ruanganDao.tampilkanSemua();
    }

    public Mahasiswa daftarkanMahasiswa(Mahasiswa mahasiswa) {
        if (mahasiswa == null) {
            throw new BookingException("Data mahasiswa tidak boleh kosong.");
        }
        if (mahasiswaDao.cariByNim(mahasiswa.getNim()).isPresent()) {
            throw new BookingException("Mahasiswa dengan NIM " + mahasiswa.getNim() + " sudah terdaftar.");
        }
        return mahasiswaDao.simpan(mahasiswa);
    }

    public List<Mahasiswa> daftarMahasiswa() {
        return mahasiswaDao.tampilkanSemua();
    }

    public PetugasPerpus tambahPetugas(PetugasPerpus petugas) {
        if (petugas == null) {
            throw new BookingException("Data petugas tidak boleh kosong.");
        }
        if (petugasDao.cariByKode(petugas.getKodePetugas()).isPresent()) {
            throw new BookingException("Kode petugas " + petugas.getKodePetugas() + " sudah terdaftar.");
        }
        return petugasDao.simpan(petugas);
    }

    public List<PetugasPerpus> daftarPetugas(boolean hanyaAktif) {
        return hanyaAktif ? petugasDao.tampilkanAktif() : petugasDao.tampilkanSemua();
    }

    public BookingRuangan buatBooking(
            String kodeRuangan,
            String nimPeminjam,
            Integer idPetugas,
            LocalDate tanggalBooking,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            int jumlahPeserta,
            String keperluan
    ) {
        RuanganPerpus ruangan = ruanganDao.cariByKode(kodeRuangan)
                .orElseThrow(() -> new BookingException("Ruangan " + kodeRuangan + " tidak ditemukan."));

        Mahasiswa mahasiswa = mahasiswaDao.cariByNim(nimPeminjam)
                .orElseThrow(() -> new BookingException("Mahasiswa dengan NIM " + nimPeminjam + " tidak ditemukan."));

        PetugasPerpus petugas = null;
        if (idPetugas != null) {
            petugas = petugasDao.cariById(idPetugas)
                    .orElseThrow(() -> new BookingException("Petugas dengan ID " + idPetugas + " tidak ditemukan."));
        }

        List<BookingRuangan> bookingHariItu = bookingDao.cariByRuanganDanTanggal(
                ruangan.getKodeRuangan(),
                tanggalBooking
        );

        bookingService.validasiBuatBooking(
                ruangan,
                mahasiswa,
                petugas,
                tanggalBooking,
                jamMulai,
                jamSelesai,
                jumlahPeserta,
                bookingHariItu
        );

        if (bookingDao.adaBentrokJadwal(
                ruangan.getKodeRuangan(),
                tanggalBooking,
                jamMulai,
                jamSelesai,
                null
        )) {
            throw new BookingException("Jadwal bentrok dengan booking aktif yang sudah tersimpan.");
        }

        BookingRuangan bookingBaru = new BookingRuangan(
                0,
                ruangan.getKodeRuangan(),
                mahasiswa.getNim(),
                petugas != null ? petugas.getIdPetugas() : null,
                tanggalBooking,
                jamMulai,
                jamSelesai,
                jumlahPeserta,
                keperluan,
                StatusBooking.TERBOOKING
        );

        return bookingDao.simpan(bookingBaru);
    }

    public List<BookingRuangan> daftarBooking() {
        return bookingDao.tampilkanSemua();
    }

    public Optional<BookingRuangan> cariBooking(int idBooking) {
        return bookingDao.cariById(idBooking);
    }

    public boolean ubahStatusBooking(int idBooking, StatusBooking statusBaru, Integer idPetugas) {
        BookingRuangan booking = bookingDao.cariById(idBooking)
                .orElseThrow(() -> new BookingException("Booking #" + idBooking + " tidak ditemukan."));

        bookingService.ubahStatusBooking(booking, statusBaru);
        return bookingDao.perbaruiStatus(idBooking, statusBaru, idPetugas);
    }
}