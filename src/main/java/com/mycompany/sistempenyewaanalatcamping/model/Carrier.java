/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */


/** Tas carrier: memiliki kapasitas dalam liter. */
public class Carrier extends AlatCamping implements DapatDisewakan {

    private static final long serialVersionUID = 1L;
    public static final int KAPASITAS_MAKSIMAL_LITER = 150;

    private int kapasitasLiter;

    public Carrier(String kodeAlat, String namaAlat, double hargaSewa, int stok, int kapasitasLiter) {
        super(kodeAlat, namaAlat, hargaSewa, stok);
        setKapasitasLiter(kapasitasLiter);
    }

    public int getKapasitasLiter() {
        return kapasitasLiter;
    }

    /** @throws IllegalArgumentException jika kapasitas di luar 1..KAPASITAS_MAKSIMAL_LITER */
    public final void setKapasitasLiter(int kapasitasLiter) {
        if (kapasitasLiter < 1 || kapasitasLiter > KAPASITAS_MAKSIMAL_LITER) {
            throw new IllegalArgumentException(
                    "Kapasitas carrier harus antara 1 dan " + KAPASITAS_MAKSIMAL_LITER + " liter.");
        }
        this.kapasitasLiter = kapasitasLiter;
    }

    @Override
    public void tampilkanInfoKhusus() {
        System.out.println("Kapasitas Carrier: " + kapasitasLiter + " liter");
    }

    @Override
    public String getInfoTeks() {
        return super.getInfoTeks() + "\nKapasitas   : " + kapasitasLiter + " liter";
    }

    @Override
    public void tampilkanStatusPenyewaan() {
        System.out.println("Carrier dapat disewakan melalui sistem penyewaan.");
    }
}
