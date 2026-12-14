/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */


/** Tenda camping: memiliki kapasitas orang dan dapat disewa serta diperiksa. */
public class Tenda extends AlatCamping implements DapatDisewakan, DapatDiperiksa {

    private static final long serialVersionUID = 1L;
    public static final int KAPASITAS_MAKSIMAL = 20;

    private int kapasitas;

    public Tenda(String kodeAlat, String namaAlat, double hargaSewa, int stok, int kapasitas) {
        super(kodeAlat, namaAlat, hargaSewa, stok);
        setKapasitas(kapasitas);
    }

    public int getKapasitas() {
        return kapasitas;
    }

    /** @throws IllegalArgumentException jika kapasitas di luar 1..KAPASITAS_MAKSIMAL */
    public final void setKapasitas(int kapasitas) {
        if (kapasitas < 1 || kapasitas > KAPASITAS_MAKSIMAL) {
            throw new IllegalArgumentException(
                    "Kapasitas tenda harus antara 1 dan " + KAPASITAS_MAKSIMAL + " orang.");
        }
        this.kapasitas = kapasitas;
    }

    @Override
    public void tampilkanInfoKhusus() {
        System.out.println("Kapasitas Tenda: " + kapasitas + " orang");
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + "\nKapasitas   : " + kapasitas + " orang";
    }

    @Override
    public void tampilkanStatusPenyewaan() {
        System.out.println("Tenda dapat disewakan melalui sistem penyewaan.");
    }

    @Override
    public String getPanduanPeriksaTeks() {
        return "Periksa kain, tiang, dan pasak.";
    }

    @Override
    public void periksaKondisi() {
        System.out.println("Pemeriksaan tenda: periksa kain, tiang, dan pasak.");
    }
}
