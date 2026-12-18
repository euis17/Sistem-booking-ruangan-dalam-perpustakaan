/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ASUS
 */

import java.util.Objects;

public class PetugasPerpus {
    private int idPetugas;
    private String kodePetugas;
    private String nama;
    private String shift;
    private boolean aktif;

    public PetugasPerpus() {
    }

    public PetugasPerpus(int idPetugas, String kodePetugas, String nama, String shift, boolean aktif) {
        this.idPetugas = idPetugas;
        setKodePetugas(kodePetugas);
        setNama(nama);
        setShift(shift);
        this.aktif = aktif;
    }

    public int getIdPetugas() {
        return idPetugas;
    }

    public void setIdPetugas(int idPetugas) {
        this.idPetugas = idPetugas;
    }

    public String getKodePetugas() {
        return kodePetugas;
    }

    public void setKodePetugas(String kodePetugas) {
        if (kodePetugas == null || kodePetugas.isBlank()) {
            throw new IllegalArgumentException("Kode petugas tidak boleh kosong.");
        }
        this.kodePetugas = kodePetugas.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama petugas tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getShift() {
        return shift;
    }

    public void setShift(String shift) {
        if (shift == null || shift.isBlank()) {
            throw new IllegalArgumentException("Shift petugas tidak boleh kosong.");
        }
        String normalized = shift.trim().toUpperCase();
        if (!normalized.equals("PAGI") && !normalized.equals("SIANG") && !normalized.equals("SORE")) {
            throw new IllegalArgumentException("Shift harus PAGI, SIANG, atau SORE.");
        }
        this.shift = normalized;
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
        if (!(o instanceof PetugasPerpus that)) return false;
        if (idPetugas > 0 && that.idPetugas > 0) {
            return idPetugas == that.idPetugas;
        }
        return Objects.equals(kodePetugas, that.kodePetugas);
    }

    @Override
    public int hashCode() {
        return idPetugas > 0 ? Objects.hash(idPetugas) : Objects.hash(kodePetugas);
    }

    @Override
    public String toString() {
        return "PetugasPerpus{" +
                "idPetugas=" + idPetugas +
                ", kodePetugas='" + kodePetugas + '\'' +
                ", nama='" + nama + '\'' +
                ", shift='" + shift + '\'' +
                ", aktif=" + aktif +
                '}';
    }
}
