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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.BookingException;
import model.RuanganPerpus;

public class RuanganPerpusDaoJdbc implements RuanganPerpusDao {
    private final KoneksiPostgres koneksi;

    public RuanganPerpusDaoJdbc(KoneksiPostgres koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("KoneksiPostgres tidak boleh null.");
        }
        this.koneksi = koneksi;
    }

    @Override
    public RuanganPerpus simpan(RuanganPerpus ruangan) {
        String sql = """
                INSERT INTO ruangan_perpus (
                    kode_ruangan, nama_ruangan, lantai_atau_area, kapasitas, aktif
                ) VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ruangan.getKodeRuangan());
            ps.setString(2, ruangan.getNamaRuangan());
            ps.setString(3, ruangan.getLantaiAtauArea());
            ps.setInt(4, ruangan.getKapasitas());
            ps.setBoolean(5, ruangan.isAktif());
            ps.executeUpdate();
            return ruangan;
        } catch (SQLException e) {
            throw new BookingException("Gagal menyimpan ruangan: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<RuanganPerpus> cariByKode(String kodeRuangan) {
        String sql = """
                SELECT kode_ruangan, nama_ruangan, lantai_atau_area, kapasitas, aktif
                FROM ruangan_perpus
                WHERE kode_ruangan = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeRuangan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari ruangan berdasarkan kode: " + e.getMessage(), e);
        }
    }

    @Override
    public List<RuanganPerpus> tampilkanSemua() {
        String sql = """
                SELECT kode_ruangan, nama_ruangan, lantai_atau_area, kapasitas, aktif
                FROM ruangan_perpus
                ORDER BY kode_ruangan
                """;
        return queryList(sql);
    }

    @Override
    public List<RuanganPerpus> tampilkanAktif() {
        String sql = """
                SELECT kode_ruangan, nama_ruangan, lantai_atau_area, kapasitas, aktif
                FROM ruangan_perpus
                WHERE aktif = TRUE
                ORDER BY kode_ruangan
                """;
        return queryList(sql);
    }

    @Override
    public boolean perbarui(RuanganPerpus ruangan) {
        String sql = """
                UPDATE ruangan_perpus
                SET nama_ruangan = ?, lantai_atau_area = ?, kapasitas = ?, aktif = ?
                WHERE kode_ruangan = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ruangan.getNamaRuangan());
            ps.setString(2, ruangan.getLantaiAtauArea());
            ps.setInt(3, ruangan.getKapasitas());
            ps.setBoolean(4, ruangan.isAktif());
            ps.setString(5, ruangan.getKodeRuangan());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BookingException("Gagal memperbarui ruangan: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean ubahStatusAktif(String kodeRuangan, boolean aktif) {
        String sql = """
                UPDATE ruangan_perpus
                SET aktif = ?
                WHERE kode_ruangan = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setString(2, kodeRuangan);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BookingException("Gagal mengubah status aktif ruangan: " + e.getMessage(), e);
        }
    }

    private List<RuanganPerpus> queryList(String sql) {
        List<RuanganPerpus> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new BookingException("Gagal memuat daftar ruangan: " + e.getMessage(), e);
        }
    }

    private RuanganPerpus mapRow(ResultSet rs) throws SQLException {
        return new RuanganPerpus(
                rs.getString("kode_ruangan"),
                rs.getString("nama_ruangan"),
                rs.getString("lantai_atau_area"),
                rs.getInt("kapasitas"),
                rs.getBoolean("aktif")
        );
    }
}
