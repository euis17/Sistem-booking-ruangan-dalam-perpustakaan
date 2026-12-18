/* 
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/SQLTemplate.sql to edit this template
 */
/**
 * Author:  ASUS
 * Created: Dec 18, 2026
 */

CREATE EXTENSION IF NOT EXISTS btree_gist;

DROP TABLE IF EXISTS booking_ruangan CASCADE;
DROP TABLE IF EXISTS petugas_perpus CASCADE;
DROP TABLE IF EXISTS mahasiswa CASCADE;
DROP TABLE IF EXISTS ruangan_perpus CASCADE;

CREATE TABLE ruangan_perpus (
    kode_ruangan     VARCHAR(20)  PRIMARY KEY,
    nama_ruangan     VARCHAR(100) NOT NULL,
    lantai_atau_area VARCHAR(50)  NOT NULL,
    kapasitas        INT          NOT NULL CHECK (kapasitas > 0),
    aktif            BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE mahasiswa (
    nim           VARCHAR(20)  PRIMARY KEY,
    nama          VARCHAR(100) NOT NULL,
    program_studi VARCHAR(80)  NOT NULL,
    no_hp         VARCHAR(20)  NOT NULL
);

CREATE TABLE petugas_perpus (
    id_petugas   SERIAL      PRIMARY KEY,
    kode_petugas VARCHAR(20) NOT NULL UNIQUE,
    nama         VARCHAR(100) NOT NULL,
    shift        VARCHAR(20) NOT NULL CHECK (shift IN ('PAGI', 'SIANG', 'SORE')),
    aktif        BOOLEAN     NOT NULL DEFAULT TRUE
);

CREATE TABLE booking_ruangan (
    id_booking     SERIAL       PRIMARY KEY,
    kode_ruangan   VARCHAR(20)  NOT NULL REFERENCES ruangan_perpus(kode_ruangan) ON UPDATE CASCADE,
    nim_peminjam   VARCHAR(20)  NOT NULL REFERENCES mahasiswa(nim) ON UPDATE CASCADE,
    id_petugas     INT          NULL REFERENCES petugas_perpus(id_petugas) ON UPDATE CASCADE,
    tanggal_booking DATE        NOT NULL,
    jam_mulai      TIME         NOT NULL,
    jam_selesai    TIME         NOT NULL,
    jumlah_peserta INT          NOT NULL CHECK (jumlah_peserta > 0),
    keperluan      VARCHAR(255) NOT NULL,
    status_booking VARCHAR(20)  NOT NULL DEFAULT 'TERBOOKING'
                   CHECK (status_booking IN ('TERBOOKING', 'SEDANG_DIPAKAI', 'SELESAI', 'DIBATALKAN')),

    CONSTRAINT chk_jam_valid CHECK (jam_selesai > jam_mulai),
    CONSTRAINT excl_booking_bentrok EXCLUDE USING gist (
        kode_ruangan WITH =,
        tanggal_booking WITH =,
        tsrange(
            (tanggal_booking + jam_mulai)::timestamp,
            (tanggal_booking + jam_selesai)::timestamp,
            '[)'
        ) WITH &&
    ) WHERE (status_booking IN ('TERBOOKING', 'SEDANG_DIPAKAI'))
);

CREATE INDEX idx_booking_ruangan_tanggal ON booking_ruangan(kode_ruangan, tanggal_booking);
CREATE INDEX idx_booking_nim ON booking_ruangan(nim_peminjam);
CREATE INDEX idx_booking_status ON booking_ruangan(status_booking);