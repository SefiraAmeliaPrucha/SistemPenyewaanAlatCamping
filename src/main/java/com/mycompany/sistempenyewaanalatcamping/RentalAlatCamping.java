/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;
/**
 *
 * @author sefir
 */

import java.io.File;
import java.io.FileWriter;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

public class RentalAlatCamping implements Serializable {

    private static final long serialVersionUID = 1L;

    private Gudang gudang;

    private ArrayList<AlatCamping> daftarAlat;
    private HashMap<String, Pelanggan> daftarPelanggan;

    public RentalAlatCamping() {

        // Composition
        gudang = new Gudang(
                "Gudang Camping Utama",
                "Bandar Lampung",
                100
        );

        // Aggregation
        daftarAlat = new ArrayList<>();
        daftarPelanggan = new HashMap<>();
    }

    public void tampilkanInfoKomponen() {
        gudang.tampilkanInfoGudang();
    }

    // Menambahkan objek ke ArrayList
    public void tambahAlat(AlatCamping alat) {
        daftarAlat.add(alat);
    }

    public ArrayList<AlatCamping> getDaftarAlat() {
        return daftarAlat;
    }

    public AlatCamping cariAlat(String kode) {

        for (AlatCamping alat : daftarAlat) {
            if (alat.getKodeAlat().equalsIgnoreCase(kode)) {
                return alat;
            }
        }

        return null;
    }

    // Menambahkan objek pelanggan ke HashMap
    public void tambahPelanggan(Pelanggan pelanggan) {
        daftarPelanggan.put(
                pelanggan.getIdPelanggan(),
                pelanggan
        );
    }

    public Pelanggan cariPelanggan(String id) {
        return daftarPelanggan.get(id);
    }

    public void tampilkanSemuaPelanggan() {

        System.out.println("\n=== DAFTAR PELANGGAN ===");

        if (daftarPelanggan.isEmpty()) {
            System.out.println("Belum ada data pelanggan.");
            return;
        }

        for (Map.Entry<String, Pelanggan> data
                : daftarPelanggan.entrySet()) {

            data.getValue().tampilkanInfo();
            System.out.println("----------------------");
        }

        System.out.println("Jumlah pelanggan: "
                + daftarPelanggan.size());
    }

    // Mencatat aktivitas ke dalam file TXT
    public void catatAktivitas(String aktivitas) {

        FileWriter writer = null;

        try {
            writer = new FileWriter("riwayat_rental.txt", true);

            writer.write(aktivitas + System.lineSeparator());

            System.out.println("Aktivitas berhasil dicatat ke file TXT.");

        } catch (IOException e) {

            System.out.println("Gagal mencatat aktivitas: "
                    + e.getMessage());

        } finally {

            try {
                if (writer != null) {
                    writer.close();
                }
            } catch (IOException e) {
                System.out.println("Gagal menutup file: "
                        + e.getMessage());
            }
        }
    }

    // Membaca dan menampilkan isi file TXT
    public void tampilkanLog() {

        File file = new File("riwayat_rental.txt");

        System.out.println("\n=== RIWAYAT AKTIVITAS RENTAL ===");

        if (!file.exists()) {
            System.out.println("File riwayat belum tersedia.");
            return;
        }

        try {
            Scanner pembaca = new Scanner(file);

            while (pembaca.hasNextLine()) {
                System.out.println(pembaca.nextLine());
            }

            pembaca.close();

        } catch (IOException e) {

            System.out.println("Gagal membaca file: "
                    + e.getMessage());
        }
    }

    // Menyimpan objek rental menggunakan Serialization
    public void simpanData() {

        try {
            FileOutputStream file =
                    new FileOutputStream("data_rental.dat");

            ObjectOutputStream output =
                    new ObjectOutputStream(file);

            output.writeObject(this);

            output.close();
            file.close();

            System.out.println("Data rental berhasil disimpan!");
            System.out.println("File: data_rental.dat");

        } catch (IOException e) {

            System.out.println("Gagal menyimpan data: "
                    + e.getMessage());
        }
    }

    // Memuat objek rental menggunakan Deserialization
    public static RentalAlatCamping muatData() {

        try {
            FileInputStream file =
                    new FileInputStream("data_rental.dat");

            ObjectInputStream input =
                    new ObjectInputStream(file);

            RentalAlatCamping rental =
                    (RentalAlatCamping) input.readObject();

            input.close();
            file.close();

            System.out.println("Data rental berhasil dimuat!");
            System.out.println("File: data_rental.dat");

            return rental;

        } catch (IOException | ClassNotFoundException e) {

            System.out.println("Data belum dapat dimuat: "
                    + e.getMessage());

            return null;
        }
    }
}