/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.mycompany.sistempenyewaanalatcamping.model;

/**
 *
 * @author sefir
 */

public interface DapatDiperiksa {
    void periksaKondisi();

    // Modul 13: versi String agar bisa ditampilkan di GUI
    default String getPanduanPeriksaTeks(){
        return "Periksa kondisi alat secara menyeluruh.";
    }
    
}
