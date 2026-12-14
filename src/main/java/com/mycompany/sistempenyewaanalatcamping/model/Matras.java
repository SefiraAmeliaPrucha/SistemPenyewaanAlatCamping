/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */

/** Matras camping: memiliki jenis bahan matras. */
public class Matras extends AlatCamping implements DapatDisewakan {

    private static final long serialVersionUID = 1L;

    private String jenisMatras;

    public Matras(String kodeAlat, String namaAlat, double hargaSewa, int stok, String jenisMatras) {
        super(kodeAlat, namaAlat, hargaSewa, stok);
        setJenisMatras(jenisMatras);
    }

    public String getJenisMatras() {
        return jenisMatras;
    }

    /** @throws IllegalArgumentException jika tidak sesuai {@link #POLA_TEKS_KHUSUS} */
    public final void setJenisMatras(String jenisMatras) {
        if (jenisMatras == null || !jenisMatras.trim().matches(POLA_TEKS_KHUSUS)) {
            throw new IllegalArgumentException("Jenis matras hanya huruf, 2-30 karakter.");
        }
        this.jenisMatras = jenisMatras.trim();
    }

    @Override
    public void tampilkanInfoKhusus() {
        System.out.println("Jenis Matras: " + jenisMatras);
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + "\nJenis Matras: " + jenisMatras;
    }

    @Override
    public void tampilkanStatusPenyewaan() {
        System.out.println("Matras dapat disewakan melalui sistem penyewaan.");
    }
}
