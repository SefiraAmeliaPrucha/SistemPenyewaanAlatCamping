/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;

/**
 *
 * @author sefir
 */

import java.io.Serializable;
public class Pelanggan implements Serializable {

    private static final long serialVersionUID = 1L;
    private String idPelanggan;
    private String nama;

    public Pelanggan(String idPelanggan, String nama) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
    }

    public String getIdPelanggan() {
        return idPelanggan;
    }

    public String getNama() {
        return nama;
    }

    public void tampilkanInfo() {

        System.out.println("ID Pelanggan : " + idPelanggan);
        System.out.println("Nama         : " + nama);
    }

    // Modul 13: versi String dari tampilkanInfo()
    public String getInfoTeks() {
        return "ID Pelanggan : " + idPelanggan + "\n"
             + "Nama         : " + nama;
    }
}
