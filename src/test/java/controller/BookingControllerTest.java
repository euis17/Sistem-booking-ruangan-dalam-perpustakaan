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
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import model.BookingException;
import model.BookingRuangan;
import model.BookingRuanganService;
import model.Mahasiswa;
import model.PetugasPerpus;
import model.RuanganPerpus;
import model.StatusBooking;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingControllerTest {
    private BookingController controller;

    @BeforeEach
    void setUp() {
        InMemoryRuanganDao ruanganDao = new InMemoryRuanganDao();
        InMemoryMahasiswaDao mahasiswaDao = new InMemoryMahasiswaDao();
        InMemoryPetugasDao petugasDao = new InMemoryPetugasDao();
        InMemoryBookingDao bookingDao = new InMemoryBookingDao();

        controller = new BookingController(
                ruanganDao,
                mahasiswaDao,
                petugasDao,
                bookingDao,
                new BookingRuanganService()
        );

        controller.tambahRuangan(new RuanganPerpus("R-101", "Ruang Diskusi A", "Lantai 1", 6, true));
        controller.daftarkanMahasiswa(new Mahasiswa("41425015", "William Samosir", "TRPL", "081234567890"));
        controller.tambahPetugas(new PetugasPerpus(0, "PTG-01", "Budi", "PAGI", true));
    }

    @Test
    void buatBooking_danUbahStatus_berhasil() {
        LocalDate tanggal = LocalDate.of(2026, 12, 20);
        BookingRuangan hasil = controller.buatBooking(
                "R-101",
                "41425015",
                1,
                tanggal,
                LocalTime.of(9, 0),
                LocalTime.of(10, 30),
                4,
                "Diskusi proyek"
        );

        assertNotNull(hasil);
        assertEquals(1, hasil.getIdBooking());
        assertEquals(StatusBooking.TERBOOKING, hasil.getStatusBooking());

        boolean updated = controller.ubahStatusBooking(hasil.getIdBooking(), StatusBooking.SEDANG_DIPAKAI, 1);
        assertTrue(updated);

        BookingRuangan tersimpan = controller.cariBooking(hasil.getIdBooking()).orElseThrow();
        assertEquals(StatusBooking.SEDANG_DIPAKAI, tersimpan.getStatusBooking());
    }

    @Test
    void buatBooking_gagalJikaBentrokJadwalDiDao() {
        LocalDate tanggal = LocalDate.of(2026, 12, 20);
        controller.buatBooking(
                "R-101",
                "41425015",
                1,
                tanggal,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                4,
                "Sesi 1"
        );

        BookingException ex = assertThrows(BookingException.class, () -> controller.buatBooking(
                "R-101",
                "41425015",
                1,
                tanggal,
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                3,
                "Sesi 2 bentrok"
        ));
        assertTrue(ex.getMessage().contains("bentrok"));
    }

    @Test
    void tambahRuangan_gagalJikaKodeDuplikat() {
        BookingException ex = assertThrows(BookingException.class, () ->
                controller.tambahRuangan(new RuanganPerpus("R-101", "Duplikat", "Lantai 1", 4, true))
        );
        assertTrue(ex.getMessage().contains("sudah terdaftar"));
    }

    private static final class InMemoryRuanganDao implements RuanganPerpusDao {
        private final Map<String, RuanganPerpus> data = new LinkedHashMap<>();

        @Override
        public RuanganPerpus simpan(RuanganPerpus ruangan) {
            data.put(ruangan.getKodeRuangan(), ruangan);
            return ruangan;
        }

        @Override
        public Optional<RuanganPerpus> cariByKode(String kodeRuangan) {
            return Optional.ofNullable(data.get(kodeRuangan));
        }

        @Override
        public List<RuanganPerpus> tampilkanSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public List<RuanganPerpus> tampilkanAktif() {
            return data.values().stream().filter(RuanganPerpus::isAktif).toList();
        }

        @Override
        public boolean perbarui(RuanganPerpus ruangan) {
            if (!data.containsKey(ruangan.getKodeRuangan())) {
                return false;
            }
            data.put(ruangan.getKodeRuangan(), ruangan);
            return true;
        }

        @Override
        public boolean ubahStatusAktif(String kodeRuangan, boolean aktif) {
            RuanganPerpus r = data.get(kodeRuangan);
            if (r == null) {
                return false;
            }
            r.setAktif(aktif);
            return true;
        }
    }

    private static final class InMemoryMahasiswaDao implements MahasiswaDao {
        private final Map<String, Mahasiswa> data = new LinkedHashMap<>();

        @Override
        public Mahasiswa simpan(Mahasiswa mahasiswa) {
            data.put(mahasiswa.getNim(), mahasiswa);
            return mahasiswa;
        }

        @Override
        public Optional<Mahasiswa> cariByNim(String nim) {
            return Optional.ofNullable(data.get(nim));
        }

        @Override
        public List<Mahasiswa> tampilkanSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public boolean perbarui(Mahasiswa mahasiswa) {
            if (!data.containsKey(mahasiswa.getNim())) {
                return false;
            }
            data.put(mahasiswa.getNim(), mahasiswa);
            return true;
        }
    }

    private static final class InMemoryPetugasDao implements PetugasPerpusDao {
        private final Map<Integer, PetugasPerpus> data = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override
        public PetugasPerpus simpan(PetugasPerpus petugas) {
            int id = petugas.getIdPetugas() > 0 ? petugas.getIdPetugas() : seq.getAndIncrement();
            petugas.setIdPetugas(id);
            data.put(id, petugas);
            return petugas;
        }

        @Override
        public Optional<PetugasPerpus> cariById(int idPetugas) {
            return Optional.ofNullable(data.get(idPetugas));
        }

        @Override
        public Optional<PetugasPerpus> cariByKode(String kodePetugas) {
            return data.values().stream()
                    .filter(p -> p.getKodePetugas().equals(kodePetugas))
                    .findFirst();
        }

        @Override
        public List<PetugasPerpus> tampilkanSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public List<PetugasPerpus> tampilkanAktif() {
            return data.values().stream().filter(PetugasPerpus::isAktif).toList();
        }

        @Override
        public boolean ubahStatusAktif(int idPetugas, boolean aktif) {
            PetugasPerpus p = data.get(idPetugas);
            if (p == null) {
                return false;
            }
            p.setAktif(aktif);
            return true;
        }
    }

    private static final class InMemoryBookingDao implements BookingRuanganDao {
        private final Map<Integer, BookingRuangan> data = new LinkedHashMap<>();
        private final AtomicInteger seq = new AtomicInteger(1);

        @Override
        public BookingRuangan simpan(BookingRuangan booking) {
            int id = booking.getIdBooking() > 0 ? booking.getIdBooking() : seq.getAndIncrement();
            booking.setIdBooking(id);
            data.put(id, booking);
            return booking;
        }

        @Override
        public Optional<BookingRuangan> cariById(int idBooking) {
            return Optional.ofNullable(data.get(idBooking));
        }

        @Override
        public List<BookingRuangan> tampilkanSemua() {
            return new ArrayList<>(data.values());
        }

        @Override
        public List<BookingRuangan> cariByRuanganDanTanggal(String kodeRuangan, LocalDate tanggal) {
            return data.values().stream()
                    .filter(b -> b.getKodeRuangan().equals(kodeRuangan) && b.getTanggalBooking().equals(tanggal))
                    .toList();
        }

        @Override
        public boolean adaBentrokJadwal(
                String kodeRuangan,
                LocalDate tanggal,
                LocalTime jamMulai,
                LocalTime jamSelesai,
                Integer excludeBookingId
        ) {
            return data.values().stream()
                    .filter(BookingRuangan::isAktif)
                    .filter(b -> b.getKodeRuangan().equals(kodeRuangan) && b.getTanggalBooking().equals(tanggal))
                    .filter(b -> excludeBookingId == null || b.getIdBooking() != excludeBookingId)
                    .anyMatch(b -> jamMulai.isBefore(b.getJamSelesai()) && jamSelesai.isAfter(b.getJamMulai()));
        }

        @Override
        public boolean perbaruiStatus(int idBooking, StatusBooking statusBaru, Integer idPetugas) {
            BookingRuangan b = data.get(idBooking);
            if (b == null) {
                return false;
            }
            b.setStatusBooking(statusBaru);
            if (idPetugas != null) {
                b.setIdPetugas(idPetugas);
            }
            return true;
        }
    }
}
