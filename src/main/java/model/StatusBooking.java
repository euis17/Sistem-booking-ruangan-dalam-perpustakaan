/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 *
 * @author ASUS
 */

public enum StatusBooking {
    TERBOOKING,
    SEDANG_DIPAKAI,
    SELESAI,
    DIBATALKAN;

    public boolean bisaTransisiKe(StatusBooking tujuan) {
        if (tujuan == null) {
            return false;
        }
        return switch (this) {
            case TERBOOKING -> tujuan == SEDANG_DIPAKAI || tujuan == DIBATALKAN;
            case SEDANG_DIPAKAI -> tujuan == SELESAI;
            case SELESAI, DIBATALKAN -> false;
        };
    }
}
