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
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.BookingException;
import model.PetugasPerpus;

public class PetugasPerpusDaoJdbc implements PetugasPerpusDao {
    private final KoneksiPostgres koneksi;

    public PetugasPerpusDaoJdbc(KoneksiPostgres koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("KoneksiPostgres tidak boleh null.");
        }
        this.koneksi = koneksi;
    }

    @Override
    public PetugasPerpus simpan(PetugasPerpus petugas) {
        String sql = """
                INSERT INTO petugas_perpus (kode_petugas, nama, shift, aktif)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, petugas.getKodePetugas());
            ps.setString(2, petugas.getNama());
            ps.setString(3, petugas.getShift());
            ps.setBoolean(4, petugas.isAktif());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    petugas.setIdPetugas(keys.getInt(1));
                }
            }
            return petugas;
        } catch (SQLException e) {
            throw new BookingException("Gagal menyimpan petugas: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<PetugasPerpus> cariById(int idPetugas) {
        String sql = """
                SELECT id_petugas, kode_petugas, nama, shift, aktif
                FROM petugas_perpus
                WHERE id_petugas = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPetugas);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari petugas berdasarkan ID: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<PetugasPerpus> cariByKode(String kodePetugas) {
        String sql = """
                SELECT id_petugas, kode_petugas, nama, shift, aktif
                FROM petugas_perpus
                WHERE kode_petugas = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodePetugas);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari petugas berdasarkan kode: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PetugasPerpus> tampilkanSemua() {
        String sql = """
                SELECT id_petugas, kode_petugas, nama, shift, aktif
                FROM petugas_perpus
                ORDER BY id_petugas
                """;
        return queryList(sql);
    }

    @Override
    public List<PetugasPerpus> tampilkanAktif() {
        String sql = """
                SELECT id_petugas, kode_petugas, nama, shift, aktif
                FROM petugas_perpus
                WHERE aktif = TRUE
                ORDER BY id_petugas
                """;
        return queryList(sql);
    }

    @Override
    public boolean ubahStatusAktif(int idPetugas, boolean aktif) {
        String sql = """
                UPDATE petugas_perpus
                SET aktif = ?
                WHERE id_petugas = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, idPetugas);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BookingException("Gagal mengubah status aktif petugas: " + e.getMessage(), e);
        }
    }

    private List<PetugasPerpus> queryList(String sql) {
        List<PetugasPerpus> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new BookingException("Gagal memuat daftar petugas: " + e.getMessage(), e);
        }
    }

    private PetugasPerpus mapRow(ResultSet rs) throws SQLException {
        return new PetugasPerpus(
                rs.getInt("id_petugas"),
                rs.getString("kode_petugas"),
                rs.getString("nama"),
                rs.getString("shift"),
                rs.getBoolean("aktif")
        );
    }
}
