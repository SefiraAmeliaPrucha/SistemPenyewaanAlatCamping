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
    private String email;     // Modul 14
    private String noTelp;    // Modul 14

    public Pelanggan(String idPelanggan, String nama) {
        this.idPelanggan = idPelanggan;
        this.nama = nama;
    }

    // Modul 14: constructor lengkap (constructor lama tetap ada)
    public Pelanggan(String idPelanggan, String nama, String email, String noTelp) {
        this(idPelanggan, nama);
        this.email = email;
        this.noTelp = noTelp;
    }

    public String getEmail() {
        return email;
    }

    public String getNoTelp() {
        return noTelp;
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
        String teks = "ID Pelanggan : " + idPelanggan + "\n"
                    + "Nama         : " + nama;
        if (email != null) {
            teks += "\nEmail        : " + email;
        }
        if (noTelp != null) {
            teks += "\nNo. Telepon  : " + noTelp;
        }
        return teks;
    }
}
