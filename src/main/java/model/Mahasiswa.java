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

public class Mahasiswa {
    private String nim;
    private String nama;
    private String programStudi;
    private String noHp;

    public Mahasiswa() {
    }

    public Mahasiswa(String nim, String nama, String programStudi, String noHp) {
        setNim(nim);
        setNama(nama);
        setProgramStudi(programStudi);
        setNoHp(noHp);
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong.");
        }
        this.nim = nim.trim();
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama mahasiswa tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        if (programStudi == null || programStudi.isBlank()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong.");
        }
        this.programStudi = programStudi.trim();
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        if (noHp == null || noHp.isBlank()) {
            throw new IllegalArgumentException("Nomor HP tidak boleh kosong.");
        }
        this.noHp = noHp.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Mahasiswa that)) return false;
        return Objects.equals(nim, that.nim);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nim);
    }

    @Override
    public String toString() {
        return "Mahasiswa{" +
                "nim='" + nim + '\'' +
                ", nama='" + nama + '\'' +
                ", programStudi='" + programStudi + '\'' +
                ", noHp='" + noHp + '\'' +
                '}';
    }
}