/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author ASUS
 */
import java.util.List;
import java.util.Optional;
import model.Mahasiswa;

public interface MahasiswaDao {
    Mahasiswa simpan(Mahasiswa mahasiswa);

    Optional<Mahasiswa> cariByNim(String nim);

    List<Mahasiswa> tampilkanSemua();

    boolean perbarui(Mahasiswa mahasiswa);
}
