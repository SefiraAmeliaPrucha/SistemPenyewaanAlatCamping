/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */


import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas induk abstrak seluruh alat camping. Seluruh aturan validasi domain
 * ditegakkan di sini (Single Source of Truth) sehingga objek yang berhasil dibuat
 * selalu dalam keadaan valid.
 */
public abstract class AlatCamping implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final double HARGA_SEWA_MINIMAL = 1;
    public static final double HARGA_SEWA_MAKSIMAL = 10_000_000;
    public static final int STOK_MAKSIMAL = 1000;
    public static final int PANJANG_NAMA_MAKSIMAL = 40;
    public static final int PANJANG_CATATAN_MAKSIMAL = 200;
    /** Kode alat: 1 huruf kapital + 3 angka, contoh T001. */
    public static final String POLA_KODE = "^[A-Z]\\d{3}$";
    /** Atribut teks khusus (bahan bakar / jenis matras): huruf dan spasi, 2-30 karakter. */
    public static final String POLA_TEKS_KHUSUS = "^[A-Za-z ]{2,30}$";

    private String kodeAlat;
    private String namaAlat;
    private double hargaSewa;
    private int stok;
    private LocalDate tanggalPengadaan;
    private String catatan;
    private boolean nonaktif;   // true = sedang perawatan, tidak boleh disewa

    /**
     * @param kodeAlat  kode unik (1 huruf + 3 angka)
     * @param namaAlat  nama alat (tidak kosong, maksimal 40 karakter)
     * @param hargaSewa harga sewa per hari
     * @param stok      jumlah stok awal
     * @throws IllegalArgumentException jika salah satu nilai melanggar aturan domain
     */
    public AlatCamping(String kodeAlat, String namaAlat, double hargaSewa, int stok) {
        setKodeAlat(kodeAlat);
        setNamaAlat(namaAlat);
        setHargaSewa(hargaSewa);
        setStok(stok);
    }

    public String getKodeAlat() { return kodeAlat; }
    public String getNamaAlat() { return namaAlat; }
    public double getHargaSewa() { return hargaSewa; }
    public int getStok() { return stok; }
    public LocalDate getTanggalPengadaan() { return tanggalPengadaan; }
    public String getCatatan() { return catatan; }
    public boolean isNonaktif() { return nonaktif; }

    public final void setKodeAlat(String kodeAlat) {
        String kode = (kodeAlat == null) ? "" : kodeAlat.trim().toUpperCase();
        if (!kode.matches(POLA_KODE)) {
            throw new IllegalArgumentException("Format kode alat: 1 huruf + 3 angka (contoh: T002).");
        }
        this.kodeAlat = kode;
    }

    public final void setNamaAlat(String namaAlat) {
        if (namaAlat == null || namaAlat.isBlank()) {
            throw new IllegalArgumentException("Nama alat tidak boleh kosong.");
        }
        if (namaAlat.trim().length() > PANJANG_NAMA_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Nama alat maksimal " + PANJANG_NAMA_MAKSIMAL + " karakter.");
        }
        this.namaAlat = namaAlat.trim();
    }

    public final void setHargaSewa(double hargaSewa) {
        if (!(hargaSewa >= HARGA_SEWA_MINIMAL && hargaSewa <= HARGA_SEWA_MAKSIMAL)) {
            throw new IllegalArgumentException(String.format(
                    "Harga sewa harus antara Rp%.0f dan Rp%.0f.", HARGA_SEWA_MINIMAL, HARGA_SEWA_MAKSIMAL));
        }
        this.hargaSewa = hargaSewa;
    }

    public final void setStok(int stok) {
        if (stok < 0 || stok > STOK_MAKSIMAL) {
            throw new IllegalArgumentException("Stok harus antara 0 dan " + STOK_MAKSIMAL + ".");
        }
        this.stok = stok;
    }

    public void setTanggalPengadaan(LocalDate tanggalPengadaan) {
        if (tanggalPengadaan != null && tanggalPengadaan.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal pengadaan tidak boleh di masa depan.");
        }
        this.tanggalPengadaan = tanggalPengadaan;
    }

    public void setCatatan(String catatan) {
        if (catatan != null && catatan.length() > PANJANG_CATATAN_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Catatan maksimal " + PANJANG_CATATAN_MAKSIMAL + " karakter.");
        }
        this.catatan = (catatan == null || catatan.isBlank()) ? null : catatan.trim();
    }

    public void setNonaktif(boolean nonaktif) {
        this.nonaktif = nonaktif;
    }

    /**
     * Menyewa satu unit alat: mengurangi stok sebesar 1.
     *
     * @throws IllegalStateException jika alat nonaktif atau stok habis
     */
    public void sewa() {
        if (nonaktif) {
            throw new IllegalStateException(
                    namaAlat + " sedang nonaktif (perawatan) dan tidak dapat disewa.");
        }
        if (stok <= 0) {
            throw new IllegalStateException("Stok " + namaAlat + " habis.");
        }
        stok--;
    }

    /** @return nama kelas konkret, misalnya "Tenda" (dipakai untuk filter di GUI) */
    public String getJenis() {
        return getClass().getSimpleName();
    }

    /** @return satu baris ringkas untuk ListView */
    public String getRingkasan() {
        return String.format("[%s] %s (%s) - Rp%.0f - Stok: %d%s",
                kodeAlat, namaAlat, getJenis(), hargaSewa, stok,
                nonaktif ? " [NONAKTIF]" : "");
    }

    /** @return informasi lengkap; subclass menambahkan atribut khususnya */
    public String getInfoTeks() {
        return "Kode        : " + kodeAlat + "\n"
             + "Nama        : " + namaAlat + "\n"
             + "Jenis       : " + getJenis() + "\n"
             + String.format("Harga Sewa  : Rp%.0f", hargaSewa) + "\n"
             + "Stok        : " + stok
             + getInfoTambahanTeks();
    }

    private String getInfoTambahanTeks() {
        StringBuilder sb = new StringBuilder();
        if (tanggalPengadaan != null) {
            sb.append("\nPengadaan   : ").append(tanggalPengadaan);
        }
        sb.append("\nStatus      : ").append(nonaktif ? "Nonaktif (perawatan)" : "Aktif");
        if (catatan != null) {
            sb.append("\nCatatan     : ").append(catatan);
        }
        return sb.toString();
    }

    public abstract void tampilkanInfoKhusus();

    public void tampilkanInfo() {
        System.out.printf("Kode: %-8s | Nama: %20s | Harga Sewa: Rp%.0f | Stok: %d%n",
                kodeAlat, namaAlat, hargaSewa, stok);
        tampilkanInfoKhusus();
    }
}
