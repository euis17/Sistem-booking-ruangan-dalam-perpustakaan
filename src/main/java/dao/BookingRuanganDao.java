/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package dao;

/**
 *
 * @author ASUS
 */
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import model.BookingRuangan;
import model.StatusBooking;

public interface BookingRuanganDao {
    BookingRuangan simpan(BookingRuangan booking);

    Optional<BookingRuangan> cariById(int idBooking);

    List<BookingRuangan> tampilkanSemua();

    List<BookingRuangan> cariByRuanganDanTanggal(String kodeRuangan, LocalDate tanggal);

    boolean adaBentrokJadwal(
            String kodeRuangan,
            LocalDate tanggal,
            LocalTime jamMulai,
            LocalTime jamSelesai,
            Integer excludeBookingId
    );

    boolean perbaruiStatus(int idBooking, StatusBooking statusBaru, Integer idPetugas);
}
