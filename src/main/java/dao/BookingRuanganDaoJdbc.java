/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author ASUS
 */
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.BookingException;
import model.BookingRuangan;
import model.StatusBooking;

public class BookingRuanganDaoJdbc implements BookingRuanganDao {
    private final KoneksiPostgres koneksi;

    public BookingRuanganDaoJdbc(KoneksiPostgres koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("KoneksiPostgres tidak boleh null.");
        }
        this.koneksi = koneksi;
    }

    @Override
    public BookingRuangan simpan(BookingRuangan booking) {
        String sql = """
                INSERT INTO booking_ruangan (
                    kode_ruangan, nim_peminjam, id_petugas, tanggal_booking,
                    jam_mulai, jam_selesai, jumlah_peserta, keperluan, status_booking
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, booking.getKodeRuangan());
            ps.setString(2, booking.getNimPeminjam());
            if (booking.getIdPetugas() == null) {
                ps.setNull(3, Types.INTEGER);
            } else {
                ps.setInt(3, booking.getIdPetugas());
            }
            ps.setDate(4, Date.valueOf(booking.getTanggalBooking()));
            ps.setTime(5, Time.valueOf(booking.getJamMulai()));
            ps.setTime(6, Time.valueOf(booking.getJamSelesai()));
            ps.setInt(7, booking.getJumlahPeserta());
            ps.setString(8, booking.getKeperluan());
            ps.setString(9, booking.getStatusBooking().name());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    booking.setIdBooking(keys.getInt(1));
                }
            }
            return booking;
        } catch (SQLException e) {
            if ("23P01".equals(e.getSQLState())) {
                throw new BookingException("Jadwal booking bentrok dengan booking aktif di database.", e);
            }
            throw new BookingException("Gagal menyimpan booking: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<BookingRuangan> cariById(int idBooking) {
        String sql = """
                SELECT id_booking, kode_ruangan, nim_peminjam, id_petugas,
                       tanggal_booking, jam_mulai, jam_selesai, jumlah_peserta,
                       keperluan, status_booking
                FROM booking_ruangan
                WHERE id_booking = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBooking);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari booking berdasarkan ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<BookingRuangan> tampilkanSemua() {
        String sql = """
                SELECT id_booking, kode_ruangan, nim_peminjam, id_petugas,
                       tanggal_booking, jam_mulai, jam_selesai, jumlah_peserta,
                       keperluan, status_booking
                FROM booking_ruangan
                ORDER BY tanggal_booking DESC, jam_mulai DESC, id_booking DESC
                """;
        List<BookingRuangan> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new BookingException("Gagal memuat daftar booking: " + e.getMessage(), e);
        }
    }

    @Override
    public List<BookingRuangan> cariByRuanganDanTanggal(String kodeRuangan, java.time.LocalDate tanggal) {
        String sql = """
                SELECT id_booking, kode_ruangan, nim_peminjam, id_petugas,
                       tanggal_booking, jam_mulai, jam_selesai, jumlah_peserta,
                       keperluan, status_booking
                FROM booking_ruangan
                WHERE kode_ruangan = ? AND tanggal_booking = ?
                ORDER BY jam_mulai ASC
                """;
        List<BookingRuangan> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeRuangan);
            ps.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(mapRow(rs));
                }
                return hasil;
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari booking per ruangan dan tanggal: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean adaBentrokJadwal(
            String kodeRuangan,
            java.time.LocalDate tanggal,
            java.time.LocalTime jamMulai,
            java.time.LocalTime jamSelesai,
            Integer excludeBookingId
    ) {
        String sql = """
                SELECT COUNT(*)
                FROM booking_ruangan
                WHERE kode_ruangan = ?
                  AND tanggal_booking = ?
                  AND status_booking IN ('TERBOOKING', 'SEDANG_DIPAKAI')
                  AND (? IS NULL OR id_booking <> ?)
                  AND jam_mulai < ?
                  AND jam_selesai > ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeRuangan);
            ps.setDate(2, Date.valueOf(tanggal));
            if (excludeBookingId == null) {
                ps.setNull(3, Types.INTEGER);
                ps.setNull(4, Types.INTEGER);
            } else {
                ps.setInt(3, excludeBookingId);
                ps.setInt(4, excludeBookingId);
            }
            ps.setTime(5, Time.valueOf(jamSelesai));
            ps.setTime(6, Time.valueOf(jamMulai));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal memeriksa bentrok jadwal: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean perbaruiStatus(int idBooking, StatusBooking statusBaru, Integer idPetugas) {
        String sql = """
                UPDATE booking_ruangan
                SET status_booking = ?,
                    id_petugas = COALESCE(?, id_petugas)
                WHERE id_booking = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, statusBaru.name());
            if (idPetugas == null) {
                ps.setNull(2, Types.INTEGER);
            } else {
                ps.setInt(2, idPetugas);
            }
            ps.setInt(3, idBooking);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if ("23P01".equals(e.getSQLState())) {
                throw new BookingException("Perubahan status memicu bentrok jadwal aktif di database.", e);
            }
            throw new BookingException("Gagal memperbarui status booking: " + e.getMessage(), e);
        }
    }

    private BookingRuangan mapRow(ResultSet rs) throws SQLException {
        int idPetugasVal = rs.getInt("id_petugas");
        Integer idPetugas = rs.wasNull() ? null : idPetugasVal;

        return new BookingRuangan(
                rs.getInt("id_booking"),
                rs.getString("kode_ruangan"),
                rs.getString("nim_peminjam"),
                idPetugas,
                rs.getDate("tanggal_booking").toLocalDate(),
                rs.getTime("jam_mulai").toLocalTime(),
                rs.getTime("jam_selesai").toLocalTime(),
                rs.getInt("jumlah_peserta"),
                rs.getString("keperluan"),
                StatusBooking.valueOf(rs.getString("status_booking"))
        );
    }
}
