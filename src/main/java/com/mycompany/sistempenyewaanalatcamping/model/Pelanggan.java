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

/** Entitas pelanggan rental dengan validasi domain pada konstruktor. */
public class Pelanggan implements Serializable {

    private static final long serialVersionUID = 1L;

    /** ID pelanggan: huruf P + 3 angka, contoh P001. */
    public static final String POLA_ID = "^P\\d{3}$";
    public static final String POLA_NAMA = "^[A-Za-z ]{3,40}$";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    /** Nomor telepon: diawali 08 dan 10-13 digit. */
    public static final String POLA_TELEPON = "^08\\d{8,11}$";
    private static final String TIDAK_ADA = "-";

    private final String idPelanggan;
    private final String nama;
    private final String email;
    private final String noTelp;

    /**
     * Membuat pelanggan tanpa email dan nomor telepon.
     *
     * @throws IllegalArgumentException jika ID atau nama tidak valid
     */
    public Pelanggan(String idPelanggan, String nama) {
        this(idPelanggan, nama, null, null);
    }

    /**
     * Membuat pelanggan lengkap. Email dan telepon boleh null (tidak diisi),
     * tetapi jika diisi harus sesuai pola.
     *
     * @throws IllegalArgumentException jika salah satu nilai tidak valid
     */
    public Pelanggan(String idPelanggan, String nama, String email, String noTelp) {
        String id = (idPelanggan == null) ? "" : idPelanggan.trim().toUpperCase();
        if (!id.matches(POLA_ID)) {
            throw new IllegalArgumentException("Format ID: huruf P + 3 angka (contoh: P004).");
        }
        if (nama == null || !nama.trim().matches(POLA_NAMA)) {
            throw new IllegalArgumentException("Nama hanya huruf, 3-40 karakter.");
        }
        if (email != null && !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@domain.com).");
        }
        if (noTelp != null && !noTelp.trim().matches(POLA_TELEPON)) {
            throw new IllegalArgumentException("No. telepon harus diawali 08 dan 10-13 digit.");
        }
        this.idPelanggan = id;
        this.nama = nama.trim();
        this.email = (email == null) ? null : email.trim();
        this.noTelp = (noTelp == null) ? null : noTelp.trim();
    }

    public String getIdPelanggan() { return idPelanggan; }
    public String getNama() { return nama; }
    public String getEmail() { return (email == null) ? TIDAK_ADA : email; }
    public String getNoTelp() { return (noTelp == null) ? TIDAK_ADA : noTelp; }

    public void tampilkanInfo() {
        System.out.println(getInfoTeks());
    }

    /** @return informasi pelanggan dalam bentuk teks untuk GUI */
    public String getInfoTeks() {
        return "ID Pelanggan : " + idPelanggan + "\n"
             + "Nama         : " + nama + "\n"
             + "Email        : " + getEmail() + "\n"
             + "No. Telepon  : " + getNoTelp();
    }
}
