/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author ASUS
 */
package model;

import java.util.Objects;

public class RuanganPerpus {
    private String kodeRuangan;
    private String namaRuangan;
    private String lantaiAtauArea;
    private int kapasitas;
    private boolean aktif;

    public RuanganPerpus() {
    }

    public RuanganPerpus(String kodeRuangan, String namaRuangan, String lantaiAtauArea, int kapasitas, boolean aktif) {
        setKodeRuangan(kodeRuangan);
        setNamaRuangan(namaRuangan);
        setLantaiAtauArea(lantaiAtauArea);
        setKapasitas(kapasitas);
        this.aktif = aktif;
    }

    public String getKodeRuangan() {
        return kodeRuangan;
    }

    public void setKodeRuangan(String kodeRuangan) {
        if (kodeRuangan == null || kodeRuangan.isBlank()) {
            throw new IllegalArgumentException("Kode ruangan tidak boleh kosong.");
        }
        this.kodeRuangan = kodeRuangan.trim();
    }

    public String getNamaRuangan() {
        return namaRuangan;
    }

    public void setNamaRuangan(String namaRuangan) {
        if (namaRuangan == null || namaRuangan.isBlank()) {
            throw new IllegalArgumentException("Nama ruangan tidak boleh kosong.");
        }
        this.namaRuangan = namaRuangan.trim();
    }

    public String getLantaiAtauArea() {
        return lantaiAtauArea;
    }

    public void setLantaiAtauArea(String lantaiAtauArea) {
        if (lantaiAtauArea == null || lantaiAtauArea.isBlank()) {
            throw new IllegalArgumentException("Lantai atau area tidak boleh kosong.");
        }
        this.lantaiAtauArea = lantaiAtauArea.trim();
    }

    public int getKapasitas() {
        return kapasitas;
    }

    public void setKapasitas(int kapasitas) {
        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas ruangan harus lebih dari 0.");
        }
        this.kapasitas = kapasitas;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof RuanganPerpus that)) return false;
        return Objects.equals(kodeRuangan, that.kodeRuangan);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeRuangan);
    }

    @Override
    public String toString() {
        return "RuanganPerpus{" +
                "kodeRuangan='" + kodeRuangan + '\'' +
                ", namaRuangan='" + namaRuangan + '\'' +
                ", lantaiAtauArea='" + lantaiAtauArea + '\'' +
                ", kapasitas=" + kapasitas +
                ", aktif=" + aktif +
                '}';
    }
}