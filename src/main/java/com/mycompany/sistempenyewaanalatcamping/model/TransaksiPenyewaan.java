/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;

import java.time.LocalDate;

/**
 * Aturan bisnis transaksi penyewaan. Tidak menyimpan state; seluruh hasil
 * dikembalikan sebagai String agar dapat ditampilkan oleh lapisan View.
 *
 * @author sefir
 */
public final class TransaksiPenyewaan {

    public static final int DURASI_MINIMAL = 1;
    public static final int DURASI_MAKSIMAL = 30;

    private TransaksiPenyewaan() {
    }

    /**
     * @return total biaya sewa = harga sewa per hari x durasi
     */
    public static double hitungTotalBiaya(AlatCamping alat, int durasiHari) {
        return alat.getHargaSewa() * durasiHari;
    }

    /**
     * Memproses penyewaan: memvalidasi aturan bisnis lalu mengurangi stok alat.
     *
     * @param pelanggan  penyewa
     * @param alat       alat yang disewa
     * @param tanggalSewa tanggal mulai sewa (tidak boleh sebelum hari ini)
     * @param durasiHari lama sewa dalam hari (DURASI_MINIMAL..DURASI_MAKSIMAL)
     * @return struk transaksi dalam bentuk teks
     * @throws DataPenyewaanException jika data tidak lengkap, durasi/tanggal tidak valid,
     *                                alat nonaktif, atau stok habis
     */
    public static String proses(Pelanggan pelanggan, AlatCamping alat,
            LocalDate tanggalSewa, int durasiHari) throws DataPenyewaanException {
        

        if (pelanggan == null || alat == null) {
            throw new DataPenyewaanException("Pelanggan dan alat wajib dipilih.");
        }
        if (tanggalSewa == null || tanggalSewa.isBefore(LocalDate.now())) {
            throw new DataPenyewaanException("Tanggal sewa tidak boleh kosong atau sebelum hari ini.");
        }
        if (durasiHari < DURASI_MINIMAL || durasiHari > DURASI_MAKSIMAL) {
            throw new DataPenyewaanException("Durasi sewa harus antara "
                    + DURASI_MINIMAL + " dan " + DURASI_MAKSIMAL + " hari.");
        }

        try {
            alat.sewa();
        } catch (IllegalStateException e) {
            throw new DataPenyewaanException(e.getMessage());
        }

        return "=== TRANSAKSI BERHASIL ===\n"
                + pelanggan.getInfoTeks() + "\n\n"
                + alat.getInfoTeks() + "\n\n"
                + "Tanggal sewa : " + tanggalSewa + "\n"
                + "Durasi       : " + durasiHari + " hari\n"
                + "Total biaya  : Rp" + String.format("%.0f", hitungTotalBiaya(alat, durasiHari)) + "\n"
                + "Sisa stok    : " + alat.getStok();
    }
}
