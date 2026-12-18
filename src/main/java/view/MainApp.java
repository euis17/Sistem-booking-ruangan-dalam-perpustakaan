/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package view;

/**
 *
 * @author ASUS
 */
import controller.BookingController;
import dao.BookingRuanganDaoJdbc;
import dao.KoneksiPostgres;
import dao.MahasiswaDaoJdbc;
import dao.PetugasPerpusDaoJdbc;
import dao.RuanganPerpusDaoJdbc;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;
import model.BookingException;
import model.BookingRuangan;
import model.BookingRuanganService;
import model.Mahasiswa;
import model.PetugasPerpus;
import model.RuanganPerpus;
import model.StatusBooking;

public class MainApp {
    private final BookingController controller;
    private final Scanner scanner;

    public MainApp(BookingController controller) {
        this.controller = controller;
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        KoneksiPostgres koneksi = new KoneksiPostgres();
        RuanganPerpusDaoJdbc ruanganDao = new RuanganPerpusDaoJdbc(koneksi);
        MahasiswaDaoJdbc mahasiswaDao = new MahasiswaDaoJdbc(koneksi);
        PetugasPerpusDaoJdbc petugasDao = new PetugasPerpusDaoJdbc(koneksi);
        BookingRuanganDaoJdbc bookingDao = new BookingRuanganDaoJdbc(koneksi);
        BookingRuanganService service = new BookingRuanganService();
        BookingController controller = new BookingController(
                ruanganDao,
                mahasiswaDao,
                petugasDao,
                bookingDao,
                service
        );

        new MainApp(controller).jalankan();
    }

    public void jalankan() {
        boolean berjalan = true;
        while (berjalan) {
            tampilkanMenu();
            String pilihan = scanner.nextLine().trim();
            try {
                switch (pilihan) {
                    case "1" -> tambahRuanganMenu();
                    case "2" -> daftarRuanganMenu();
                    case "3" -> daftarkanMahasiswaMenu();
                    case "4" -> tambahPetugasMenu();
                    case "5" -> buatBookingMenu();
                    case "6" -> daftarBookingMenu();
                    case "7" -> ubahStatusBookingMenu();
                    case "0" -> {
                        berjalan = false;
                        System.out.println("Keluar dari aplikasi.");
                    }
                    default -> System.out.println("Pilihan tidak valid.");
                }
            } catch (BookingException | IllegalArgumentException | DateTimeParseException e) {
                System.out.println("[ERROR] " + e.getMessage());
            }
            System.out.println();
        }
    }

    private void tampilkanMenu() {
        System.out.println("=== SISTEM BOOKING RUANGAN PERPUSTAKAAN ===");
        System.out.println("1. Tambah Ruangan");
        System.out.println("2. Lihat Daftar Ruangan");
        System.out.println("3. Daftarkan Mahasiswa");
        System.out.println("4. Tambah Petugas Perpustakaan");
        System.out.println("5. Buat Booking Ruangan");
        System.out.println("6. Lihat Daftar Booking");
        System.out.println("7. Ubah Status Booking");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu: ");
    }

    private void tambahRuanganMenu() {
        System.out.print("Kode ruangan: ");
        String kode = scanner.nextLine();
        System.out.print("Nama ruangan: ");
        String nama = scanner.nextLine();
        System.out.print("Lantai / area: ");
        String area = scanner.nextLine();
        System.out.print("Kapasitas: ");
        int kapasitas = Integer.parseInt(scanner.nextLine().trim());

        RuanganPerpus ruangan = new RuanganPerpus(kode, nama, area, kapasitas, true);
        controller.tambahRuangan(ruangan);
        System.out.println("Ruangan berhasil disimpan: " + ruangan.getKodeRuangan());
    }

    private void daftarRuanganMenu() {
        List<RuanganPerpus> daftar = controller.daftarRuangan(false);
        if (daftar.isEmpty()) {
            System.out.println("Belum ada data ruangan.");
            return;
        }
        for (RuanganPerpus r : daftar) {
            System.out.printf("- %s | %s | %s | kap: %d | aktif: %s%n",
                    r.getKodeRuangan(), r.getNamaRuangan(), r.getLantaiAtauArea(), r.getKapasitas(), r.isAktif());
        }
    }

    private void daftarkanMahasiswaMenu() {
        System.out.print("NIM: ");
        String nim = scanner.nextLine();
        System.out.print("Nama: ");
        String nama = scanner.nextLine();
        System.out.print("Program studi: ");
        String prodi = scanner.nextLine();
        System.out.print("No HP: ");
        String noHp = scanner.nextLine();

        Mahasiswa mhs = new Mahasiswa(nim, nama, prodi, noHp);
        controller.daftarkanMahasiswa(mhs);
        System.out.println("Mahasiswa berhasil didaftarkan: " + mhs.getNim());
    }

    private void tambahPetugasMenu() {
        System.out.print("Kode petugas: ");
        String kode = scanner.nextLine();
        System.out.print("Nama petugas: ");
        String nama = scanner.nextLine();
        System.out.print("Shift (PAGI/SIANG/SORE): ");
        String shift = scanner.nextLine();

        PetugasPerpus petugas = new PetugasPerpus(0, kode, nama, shift, true);
        controller.tambahPetugas(petugas);
        System.out.println("Petugas berhasil disimpan dengan ID: " + petugas.getIdPetugas());
    }

    private void buatBookingMenu() {
        System.out.print("Kode ruangan: ");
        String kodeRuangan = scanner.nextLine().trim();
        System.out.print("NIM peminjam: ");
        String nim = scanner.nextLine().trim();
        System.out.print("ID petugas (kosongkan jika belum ada): ");
        String idPetugasStr = scanner.nextLine().trim();
        Integer idPetugas = idPetugasStr.isEmpty() ? null : Integer.parseInt(idPetugasStr);

        System.out.print("Tanggal (YYYY-MM-DD): ");
        LocalDate tanggal = LocalDate.parse(scanner.nextLine().trim());
        System.out.print("Jam mulai (HH:MM): ");
        LocalTime jamMulai = LocalTime.parse(scanner.nextLine().trim());
        System.out.print("Jam selesai (HH:MM): ");
        LocalTime jamSelesai = LocalTime.parse(scanner.nextLine().trim());
        System.out.print("Jumlah peserta: ");
        int jumlahPeserta = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Keperluan: ");
        String keperluan = scanner.nextLine();

        BookingRuangan hasil = controller.buatBooking(
                kodeRuangan, nim, idPetugas, tanggal, jamMulai, jamSelesai, jumlahPeserta, keperluan
        );
        System.out.println("Booking berhasil dibuat dengan ID: " + hasil.getIdBooking());
    }

    private void daftarBookingMenu() {
        List<BookingRuangan> daftar = controller.daftarBooking();
        if (daftar.isEmpty()) {
            System.out.println("Belum ada data booking.");
            return;
        }
        for (BookingRuangan b : daftar) {
            System.out.printf("#%d | %s | NIM %s | %s %s-%s | peserta %d | %s%n",
                    b.getIdBooking(), b.getKodeRuangan(), b.getNimPeminjam(),
                    b.getTanggalBooking(), b.getJamMulai(), b.getJamSelesai(),
                    b.getJumlahPeserta(), b.getStatusBooking());
        }
    }

    private void ubahStatusBookingMenu() {
        System.out.print("ID booking: ");
        int idBooking = Integer.parseInt(scanner.nextLine().trim());
        System.out.print("Status baru (TERBOOKING/SEDANG_DIPAKAI/SELESAI/DIBATALKAN): ");
        StatusBooking statusBaru = StatusBooking.valueOf(scanner.nextLine().trim().toUpperCase());
        System.out.print("ID petugas (kosongkan jika tidak diubah): ");
        String idPetugasStr = scanner.nextLine().trim();
        Integer idPetugas = idPetugasStr.isEmpty() ? null : Integer.parseInt(idPetugasStr);

        boolean ok = controller.ubahStatusBooking(idBooking, statusBaru, idPetugas);
        System.out.println(ok ? "Status booking diperbarui." : "Booking tidak ditemukan.");
    }
}
