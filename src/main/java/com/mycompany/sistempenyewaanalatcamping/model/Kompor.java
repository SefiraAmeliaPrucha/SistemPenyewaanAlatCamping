/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */

/** Kompor portable: memiliki jenis bahan bakar. */
public class Kompor extends AlatCamping implements DapatDisewakan {

    private static final long serialVersionUID = 1L;

    private String jenisBahanBakar;

    public Kompor(String kodeAlat, String namaAlat, double hargaSewa, int stok, String jenisBahanBakar) {
        super(kodeAlat, namaAlat, hargaSewa, stok);
        setJenisBahanBakar(jenisBahanBakar);
    }

    public String getJenisBahanBakar() {
        return jenisBahanBakar;
    }

    /** @throws IllegalArgumentException jika tidak sesuai {@link #POLA_TEKS_KHUSUS} */
    public final void setJenisBahanBakar(String jenisBahanBakar) {
        if (jenisBahanBakar == null || !jenisBahanBakar.trim().matches(POLA_TEKS_KHUSUS)) {
            throw new IllegalArgumentException("Jenis bahan bakar hanya huruf, 2-30 karakter.");
        }
        this.jenisBahanBakar = jenisBahanBakar.trim();
    }

    @Override
    public void tampilkanInfoKhusus() {
        System.out.println("Jenis Bahan Bakar: " + jenisBahanBakar);
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + "\nBahan Bakar : " + jenisBahanBakar;
    }

    @Override
    public void tampilkanStatusPenyewaan() {
        System.out.println("Kompor dapat disewakan melalui sistem penyewaan.");
    }
}
