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
import java.time.LocalDate;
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

    // =====================================================
    // ===== METHOD HELPER GUI (Modul 13) ==================
    // Semua method mengembalikan String / melempar exception
    // agar GUI tidak perlu bergantung pada System.out
    // =====================================================

    public static String validasiTeks(String teks, String namaField)
            throws DataPenyewaanException {
        if (teks == null || teks.trim().isEmpty()) {
            throw new DataPenyewaanException(namaField + " tidak boleh kosong.");
        }
        return teks.trim();
    }

    public int getJumlahAlat() {
        return daftarAlat.size();
    }

    public int getJumlahPelanggan() {
        return daftarPelanggan.size();
    }

    public String getInfoGudangTeks() {
        return gudang.getInfoTeks();
    }

    // Pencarian + filter jenis (dipakai live search)
    public ArrayList<AlatCamping> cariAlatFilter(String keyword, String jenis) {
        ArrayList<AlatCamping> hasil = new ArrayList<>();
        String kw = (keyword == null) ? "" : keyword.trim().toLowerCase();

        for (AlatCamping alat : daftarAlat) {
            boolean cocokJenis = jenis == null || jenis.equals("Semua")
                    || alat.getJenis().equalsIgnoreCase(jenis);
            boolean cocokKata = kw.isEmpty()
                    || alat.getNamaAlat().toLowerCase().contains(kw)
                    || alat.getKodeAlat().toLowerCase().contains(kw);

            if (cocokJenis && cocokKata) {
                hasil.add(alat);
            }
        }
        return hasil;
    }

    // Membuat objek alat sesuai jenis (polimorfisme) dari input GUI (String)
    public AlatCamping tambahAlatBaru(String jenis, String kode, String nama,
            String hargaStr, String stokStr, String khusus)
            throws DataPenyewaanException {

        jenis = validasiTeks(jenis, "Jenis alat");
        kode = validasiTeks(kode, "Kode alat");
        nama = validasiTeks(nama, "Nama alat");
        khusus = validasiTeks(khusus, "Atribut khusus");

        if (cariAlat(kode) != null) {
            throw new DataPenyewaanException("Kode alat sudah digunakan.");
        }

        double harga;
        int stok;
        try {
            harga = Double.parseDouble(validasiTeks(hargaStr, "Harga sewa"));
            stok = Integer.parseInt(validasiTeks(stokStr, "Stok"));
        } catch (NumberFormatException e) {
            throw new DataPenyewaanException("Harga dan stok harus berupa angka.");
        }

        if (harga <= 0) {
            throw new DataPenyewaanException("Harga sewa harus lebih dari 0.");
        }
        if (stok < 0) {
            throw new DataPenyewaanException("Stok tidak boleh negatif.");
        }

        AlatCamping alatBaru;
        switch (jenis) {
            case "Tenda":
            case "Carrier":
                int angka;
                try {
                    angka = Integer.parseInt(khusus);
                } catch (NumberFormatException e) {
                    throw new DataPenyewaanException("Kapasitas harus berupa angka.");
                }
                if (angka <= 0) {
                    throw new DataPenyewaanException("Kapasitas harus lebih dari 0.");
                }
                alatBaru = jenis.equals("Tenda")
                        ? new Tenda(kode, nama, harga, stok, angka)
                        : new Carrier(kode, nama, harga, stok, angka);
                break;
            case "Kompor":
                alatBaru = new Kompor(kode, nama, harga, stok, khusus);
                break;
            case "Matras":
                alatBaru = new Matras(kode, nama, harga, stok, khusus);
                break;
            default:
                throw new DataPenyewaanException("Jenis alat tidak dikenal.");
        }

        tambahAlat(alatBaru);
        catatAktivitas("Alat baru ditambahkan: " + nama + " dengan kode " + kode);
        return alatBaru;
    }

    public Pelanggan tambahPelangganBaru(String id, String nama)
            throws DataPenyewaanException {

        id = validasiTeks(id, "ID pelanggan");
        nama = validasiTeks(nama, "Nama pelanggan");

        if (cariPelanggan(id) != null) {
            throw new DataPenyewaanException("ID pelanggan sudah terdaftar.");
        }

        Pelanggan baru = new Pelanggan(id, nama);
        tambahPelanggan(baru);
        catatAktivitas("Pelanggan baru ditambahkan: " + nama + " dengan ID " + id);
        return baru;
    }

    // Transaksi sewa untuk GUI: memakai TransaksiPenyewaan yang sudah ada
    public String sewaAlat(String idPelanggan, String kodeAlat)
            throws DataPenyewaanException {

        idPelanggan = validasiTeks(idPelanggan, "ID pelanggan");
        kodeAlat = validasiTeks(kodeAlat, "Kode alat");

        Pelanggan pelanggan = cariPelanggan(idPelanggan);
        if (pelanggan == null) {
            throw new DataPenyewaanException(
                    "Pelanggan dengan ID " + idPelanggan + " tidak ditemukan.");
        }

        AlatCamping alat = cariAlat(kodeAlat);
        if (alat == null) {
            throw new DataPenyewaanException(
                    "Alat dengan kode " + kodeAlat + " tidak ditemukan.");
        }

        boolean berhasil = new TransaksiPenyewaan().prosesSewa(pelanggan, alat);
        if (!berhasil) {
            throw new DataPenyewaanException(
                    "Transaksi gagal. Stok " + alat.getNamaAlat() + " habis.");
        }

        catatAktivitas("Pelanggan " + pelanggan.getNama() + " berhasil menyewa "
                + alat.getNamaAlat() + ". Sisa stok: " + alat.getStok());

        return "=== TRANSAKSI BERHASIL ===\n"
                + pelanggan.getInfoTeks() + "\n\n"
                + alat.getInfoTeks() + "\n\n"
                + "Sisa stok sekarang: " + alat.getStok();
    }

    public String getDaftarPelangganTeks() {
        if (daftarPelanggan.isEmpty()) {
            return "Belum ada data pelanggan.";
        }
        StringBuilder sb = new StringBuilder();
        for (Pelanggan p : daftarPelanggan.values()) {
            sb.append(p.getInfoTeks()).append("\n----------------------\n");
        }
        sb.append("Jumlah pelanggan: ").append(daftarPelanggan.size());
        return sb.toString();
    }

    public String getRiwayatTeks() {
        File file = new File("riwayat_rental.txt");
        if (!file.exists()) {
            return "File riwayat belum tersedia.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner pembaca = new Scanner(file)) {
            while (pembaca.hasNextLine()) {
                sb.append(pembaca.nextLine()).append("\n");
            }
        } catch (IOException e) {
            return "Gagal membaca file: " + e.getMessage();
        }
        return sb.length() == 0 ? "Riwayat masih kosong." : sb.toString();
    }

    // =====================================================
    // ===== METHOD TAMBAHAN MODUL 14 ======================
    // =====================================================

    // Overload: tambah alat lengkap dengan metadata dari form FXML
    public AlatCamping tambahAlatBaru(String jenis, String kode, String nama,
            String hargaStr, String stokStr, String khusus,
            LocalDate tanggal, String catatan, boolean nonaktif)
            throws DataPenyewaanException {

        AlatCamping alat = tambahAlatBaru(jenis, kode, nama, hargaStr, stokStr, khusus);
        alat.setTanggalPengadaan(tanggal);
        alat.setCatatan(catatan);
        alat.setNonaktif(nonaktif);
        return alat;
    }

    public void hapusAlat(String kode) throws DataPenyewaanException {
        AlatCamping alat = cariAlat(validasiTeks(kode, "Kode alat"));
        if (alat == null) {
            throw new DataPenyewaanException("Alat dengan kode " + kode + " tidak ditemukan.");
        }
        daftarAlat.remove(alat);
        catatAktivitas("Alat dihapus: " + alat.getNamaAlat() + " (" + alat.getKodeAlat() + ")");
    }

    public void ubahStok(String kode, int stokBaru) throws DataPenyewaanException {
        AlatCamping alat = cariAlat(validasiTeks(kode, "Kode alat"));
        if (alat == null) {
            throw new DataPenyewaanException("Alat dengan kode " + kode + " tidak ditemukan.");
        }
        if (stokBaru < 0) {
            throw new DataPenyewaanException("Stok tidak boleh negatif.");
        }
        alat.setStok(stokBaru);
        catatAktivitas("Stok " + alat.getNamaAlat() + " diubah menjadi " + stokBaru);
    }

    // Overload: pelanggan dengan email dan nomor telepon
    public Pelanggan tambahPelangganBaru(String id, String nama, String email, String telp)
            throws DataPenyewaanException {

        id = validasiTeks(id, "ID pelanggan");
        nama = validasiTeks(nama, "Nama pelanggan");

        if (cariPelanggan(id) != null) {
            throw new DataPenyewaanException("ID pelanggan sudah terdaftar.");
        }

        Pelanggan baru = new Pelanggan(id, nama, email, telp);
        tambahPelanggan(baru);
        catatAktivitas("Pelanggan baru ditambahkan: " + nama + " dengan ID " + id);
        return baru;
    }

    // Daftar pelanggan terurut (untuk ListView dan ComboBox)
    public ArrayList<Pelanggan> getDaftarPelanggan() {
        ArrayList<Pelanggan> hasil = new ArrayList<>(daftarPelanggan.values());
        hasil.sort((a, b) -> a.getIdPelanggan().compareToIgnoreCase(b.getIdPelanggan()));
        return hasil;
    }

    // Overload transaksi: tanggal, durasi, total biaya, dan aturan alat nonaktif
    public String sewaAlat(String idPelanggan, String kodeAlat, LocalDate tanggal, int durasiHari)
            throws DataPenyewaanException {

        if (tanggal == null) {
            throw new DataPenyewaanException("Tanggal sewa wajib diisi.");
        }
        if (durasiHari < 1) {
            throw new DataPenyewaanException("Durasi sewa minimal 1 hari.");
        }

        AlatCamping alat = cariAlat(validasiTeks(kodeAlat, "Kode alat"));
        if (alat != null && alat.isNonaktif()) {
            throw new DataPenyewaanException(
                    alat.getNamaAlat() + " sedang nonaktif (perawatan) dan tidak dapat disewa.");
        }

        String hasil = sewaAlat(idPelanggan, kodeAlat);   // method lama (Modul 13)
        double total = alat.getHargaSewa() * durasiHari;

        catatAktivitas("Detail sewa: " + alat.getNamaAlat() + ", mulai " + tanggal
                + ", " + durasiHari + " hari, total Rp" + String.format("%.0f", total));

        return hasil + "\n\nTanggal sewa : " + tanggal
                + "\nDurasi       : " + durasiHari + " hari"
                + "\nTotal biaya  : Rp" + String.format("%.0f", total);
    }
}
