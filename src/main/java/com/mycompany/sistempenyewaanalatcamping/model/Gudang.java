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

/** Gudang penyimpanan alat (bagian dari RentalAlatCamping: Composition). */
public class Gudang implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String namaGudang;
    private final String lokasi;
    private final int kapasitas;

    public Gudang(String namaGudang, String lokasi, int kapasitas) {
        this.namaGudang = namaGudang;
        this.lokasi = lokasi;
        this.kapasitas = kapasitas;
    }

    public void tampilkanInfoGudang() {
        System.out.println("=== INFORMASI GUDANG ===");
        System.out.println(getInfoTeks());
    }

    /** @return informasi gudang dalam bentuk teks untuk ditampilkan di GUI */
    public String getInfoTeks() {
        return "Nama Gudang : " + namaGudang + "\n"
             + "Lokasi      : " + lokasi + "\n"
             + "Kapasitas   : " + kapasitas + " alat";
    }
}
