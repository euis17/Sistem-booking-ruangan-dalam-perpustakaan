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
import model.RuanganPerpus;

public interface RuanganPerpusDao {
    RuanganPerpus simpan(RuanganPerpus ruangan);

    Optional<RuanganPerpus> cariByKode(String kodeRuangan);

    List<RuanganPerpus> tampilkanSemua();

    List<RuanganPerpus> tampilkanAktif();

    boolean perbarui(RuanganPerpus ruangan);

    boolean ubahStatusAktif(String kodeRuangan, boolean aktif);
}