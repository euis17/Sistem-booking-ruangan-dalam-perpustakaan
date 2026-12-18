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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BookingRuanganServiceTest {
    private BookingRuanganService service;
    private RuanganPerpus ruanganAktif;
    private Mahasiswa mahasiswa;
    private PetugasPerpus petugasAktif;

    @BeforeEach
    void setUp() {
        service = new BookingRuanganService();
        ruanganAktif = new RuanganPerpus("R-101", "Ruang Diskusi A", "Lantai 1", 6, true);
        mahasiswa = new Mahasiswa("41425015", "William Samosir", "TRPL", "081234567890");
        petugasAktif = new PetugasPerpus(1, "PTG-01", "Budi", "PAGI", true);
    }

    @Test
    void validasiBuatBooking_berhasilJikaDataValidDanTidakBentrok() {
        LocalDate tanggal = LocalDate.of(2026, 12, 20);

        assertDoesNotThrow(() -> service.validasiBuatBooking(
                ruanganAktif,
                mahasiswa,
                petugasAktif,
                tanggal,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                4,
                List.of()
        ));
    }

    @Test
    void validasiBuatBooking_gagalJikaRuanganTidakAktif() {
        RuanganPerpus ruanganNonAktif = new RuanganPerpus("R-102", "Ruang Diskusi B", "Lantai 2", 8, false);
        LocalDate tanggal = LocalDate.of(2026, 12, 20);

        BookingException ex = assertThrows(BookingException.class, () -> service.validasiBuatBooking(
                ruanganNonAktif,
                mahasiswa,
                petugasAktif,
                tanggal,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                4,
                List.of()
        ));
        assertTrue(ex.getMessage().contains("tidak aktif"));
    }

    @Test
    void validasiBuatBooking_gagalJikaMelebihiKapasitas() {
        LocalDate tanggal = LocalDate.of(2026, 12, 20);

        BookingException ex = assertThrows(BookingException.class, () -> service.validasiBuatBooking(
                ruanganAktif,
                mahasiswa,
                petugasAktif,
                tanggal,
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                7,
                List.of()
        ));
        assertTrue(ex.getMessage().contains("kapasitas"));
    }

    @Test
    void validasiBuatBooking_gagalJikaBentrokDenganBookingAktif() {
        LocalDate tanggal = LocalDate.of(2026, 12, 20);
        BookingRuangan existing = new BookingRuangan(
                10,
                "R-101",
                "41425099",
                1,
                tanggal,
                LocalTime.of(10, 0),
                LocalTime.of(12, 0),
                4,
                "Diskusi kelompok",
                StatusBooking.TERBOOKING
        );

        BookingException ex = assertThrows(BookingException.class, () -> service.validasiBuatBooking(
                ruanganAktif,
                mahasiswa,
                petugasAktif,
                tanggal,
                LocalTime.of(9, 30),
                LocalTime.of(10, 30),
                3,
                List.of(existing)
        ));
        assertTrue(ex.getMessage().contains("bentrok"));
    }

    @Test
    void ubahStatusBooking_mengikutiAturanTransisiValid() {
        BookingRuangan booking = new BookingRuangan(
                1,
                "R-101",
                "41425015",
                1,
                LocalDate.of(2026, 12, 20),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0),
                4,
                "Belajar bareng",
                StatusBooking.TERBOOKING
        );

        service.ubahStatusBooking(booking, StatusBooking.SEDANG_DIPAKAI);
        assertEquals(StatusBooking.SEDANG_DIPAKAI, booking.getStatusBooking());

        service.ubahStatusBooking(booking, StatusBooking.SELESAI);
        assertEquals(StatusBooking.SELESAI, booking.getStatusBooking());

        assertThrows(BookingException.class, () -> service.ubahStatusBooking(booking, StatusBooking.TERBOOKING));
    }
}
