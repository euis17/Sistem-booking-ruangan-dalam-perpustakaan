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
import model.Mahasiswa;

public class MahasiswaDaoJdbc implements MahasiswaDao {
    private final KoneksiPostgres koneksi;

    public MahasiswaDaoJdbc(KoneksiPostgres koneksi) {
        if (koneksi == null) {
            throw new IllegalArgumentException("KoneksiPostgres tidak boleh null.");
        }
        this.koneksi = koneksi;
    }

    @Override
    public Mahasiswa simpan(Mahasiswa mahasiswa) {
        String sql = """
                INSERT INTO mahasiswa (nim, nama, program_studi, no_hp)
                VALUES (?, ?, ?, ?)
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mahasiswa.getNim());
            ps.setString(2, mahasiswa.getNama());
            ps.setString(3, mahasiswa.getProgramStudi());
            ps.setString(4, mahasiswa.getNoHp());
            ps.executeUpdate();
            return mahasiswa;
        } catch (SQLException e) {
            throw new BookingException("Gagal menyimpan mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Mahasiswa> cariByNim(String nim) {
        String sql = """
                SELECT nim, nama, program_studi, no_hp
                FROM mahasiswa
                WHERE nim = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new BookingException("Gagal mencari mahasiswa berdasarkan NIM: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Mahasiswa> tampilkanSemua() {
        String sql = """
                SELECT nim, nama, program_studi, no_hp
                FROM mahasiswa
                ORDER BY nim
                """;
        List<Mahasiswa> hasil = new ArrayList<>();
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                hasil.add(mapRow(rs));
            }
            return hasil;
        } catch (SQLException e) {
            throw new BookingException("Gagal memuat daftar mahasiswa: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean perbarui(Mahasiswa mahasiswa) {
        String sql = """
                UPDATE mahasiswa
                SET nama = ?, program_studi = ?, no_hp = ?
                WHERE nim = ?
                """;
        try (Connection conn = koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, mahasiswa.getNama());
            ps.setString(2, mahasiswa.getProgramStudi());
            ps.setString(3, mahasiswa.getNoHp());
            ps.setString(4, mahasiswa.getNim());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new BookingException("Gagal memperbarui data mahasiswa: " + e.getMessage(), e);
        }
    }

    private Mahasiswa mapRow(ResultSet rs) throws SQLException {
        return new Mahasiswa(
                rs.getString("nim"),
                rs.getString("nama"),
                rs.getString("program_studi"),
                rs.getString("no_hp")
        );
    }
}