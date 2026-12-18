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
import model.PetugasPerpus;

public interface PetugasPerpusDao {
    PetugasPerpus simpan(PetugasPerpus petugas);

    Optional<PetugasPerpus> cariById(int idPetugas);

    Optional<PetugasPerpus> cariByKode(String kodePetugas);

    List<PetugasPerpus> tampilkanSemua();

    List<PetugasPerpus> tampilkanAktif();

    boolean ubahStatusAktif(int idPetugas, boolean aktif);
}