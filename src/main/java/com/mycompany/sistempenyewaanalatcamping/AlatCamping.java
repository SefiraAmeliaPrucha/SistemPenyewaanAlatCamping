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
import java.time.LocalDate;

public abstract class AlatCamping implements Serializable {

    private static final long serialVersionUID = 1L;
    private String kodeAlat;
    private String namaAlat;
    private double hargaSewa;
    private int stok;
    
    // Modul 14: metadata dari form input (default aman untuk data lama)
    private LocalDate tanggalPengadaan;
    private String catatan;
    private boolean nonaktif;   // true = sedang perawatan, tidak boleh disewa

    private static int totalAlat = 0;
    
    public AlatCamping(String kodeAlat, String namaAlat, double hargaSewa, int stok){
        this.kodeAlat = kodeAlat;
        this.namaAlat = namaAlat;
        setHargaSewa(hargaSewa);
        setStok(stok);
        
        
        totalAlat++;
    }
    
    public String getKodeAlat(){
        return this.kodeAlat;
    }
    
    public String getNamaAlat(){
        return this.namaAlat;
    }
    
    public double getHargaSewa(){
        return this.hargaSewa;
    }
    
    public int getStok(){
        return this.stok;
    }
    
    public void setKodeAlat(String kodeAlat){
        this.kodeAlat = kodeAlat;
    }
    
    public void setHargaSewa(double hargaSewa){
        if (hargaSewa > 0) {
            this.hargaSewa = hargaSewa;
        }else{
            System.out.println("Harga sewa harus lebih dari 0.");
        }
    }
    
    public void setStok(int stok){
        if (stok >= 0) {
            this.stok = stok;
        }else{
            System.out.println("Stok tidak boleh negatif.");
        }
    }
    
    
   
    
    public static int getTotalAlat(){
        return totalAlat;
    }
    
    // ====== Tambahan Modul 13 (dipakai oleh GUI JavaFX) ======
    public String getJenis(){
        return getClass().getSimpleName();
    }

    // Satu baris ringkas untuk ditampilkan di ListView
    public String getRingkasan(){
        return String.format("[%s] %s (%s) - Rp%.0f - Stok: %d%s",
                this.kodeAlat, this.namaAlat, getJenis(),
                this.hargaSewa, this.stok,
                this.nonaktif ? " [NONAKTIF]" : "");
    }

    // Versi String dari tampilkanInfo(); subclass menambahkan info khusus
    public String getInfoTeks(){
        return "Kode        : " + this.kodeAlat + "\n"
             + "Nama        : " + this.namaAlat + "\n"
             + "Jenis       : " + getJenis() + "\n"
             + String.format("Harga Sewa  : Rp%.0f%n", this.hargaSewa)
             + "Stok        : " + this.stok
             + getInfoTambahanTeks();
    }

    // ====== Tambahan Modul 14 ======
    public LocalDate getTanggalPengadaan(){ return tanggalPengadaan; }
    public void setTanggalPengadaan(LocalDate tanggalPengadaan){ this.tanggalPengadaan = tanggalPengadaan; }

    public String getCatatan(){ return catatan; }
    public void setCatatan(String catatan){ this.catatan = catatan; }

    public boolean isNonaktif(){ return nonaktif; }
    public void setNonaktif(boolean nonaktif){ this.nonaktif = nonaktif; }

    private String getInfoTambahanTeks(){
        StringBuilder sb = new StringBuilder();
        if (tanggalPengadaan != null) {
            sb.append("\nPengadaan   : ").append(tanggalPengadaan);
        }
        sb.append("\nStatus      : ").append(nonaktif ? "Nonaktif (perawatan)" : "Aktif");
        if (catatan != null && !catatan.isEmpty()) {
            sb.append("\nCatatan     : ").append(catatan);
        }
        return sb.toString();
    }

    //Abstract Method
    public abstract void tampilkanInfoKhusus();
    
    public void tampilkanInfo(){
        System.out.printf("Kode: %-8s | Nama: %20s | Harga Sewa: Rp%.0f | Stok: %d%n", this.kodeAlat, this.namaAlat, this.hargaSewa, this.stok);
        tampilkanInfoKhusus();
    
    }
    
    public void sewa(){
        if(this.stok > 0){
            this.stok--;
            System.out.println("Alat berhasil disewa.");
            System.out.println("Sisa stok: " + this.stok);   
        }else{
            System.out.println("Maaf, stok alat sedang habis.");
        }
    }
    
}
