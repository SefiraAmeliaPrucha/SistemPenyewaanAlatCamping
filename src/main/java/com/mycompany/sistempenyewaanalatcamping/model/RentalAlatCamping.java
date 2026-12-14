/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.model;
/**
 *
 * @author sefir
 */

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Scanner;

/**
 * Model pengelola data rental: koleksi alat, data pelanggan, aturan bisnis,
 * transaksi sewa, serta persistensi berbasis File I/O ({@code .dat} dan {@code .txt}).
 * Kelas ini tidak mengenal JavaFX sama sekali.
 */
public class RentalAlatCamping {

    public static final String FILE_DATABASE_DEFAULT = "data_rental.dat";
    public static final String FILE_RIWAYAT_DEFAULT = "riwayat_rental.txt";
    public static final String FILTER_SEMUA = "Semua";

    private final Gudang gudang;                       // Composition
    private final String fileDatabase;
    private final String fileRiwayat;
    private ArrayList<AlatCamping> daftarAlat;          // Aggregation
    private HashMap<String, Pelanggan> daftarPelanggan; // Aggregation

    /** Membuat model dengan nama berkas bawaan. */
    public RentalAlatCamping() {
        this(FILE_DATABASE_DEFAULT, FILE_RIWAYAT_DEFAULT);
    }

    /**
     * Membuat model dengan berkas tertentu (berguna untuk pengujian terisolasi).
     *
     * @param fileDatabase jalur berkas serialisasi (.dat)
     * @param fileRiwayat  jalur berkas riwayat aktivitas (.txt)
     */
    public RentalAlatCamping(String fileDatabase, String fileRiwayat) {
        this.gudang = new Gudang("Gudang Camping Utama", "Bandar Lampung", 100);
        this.fileDatabase = fileDatabase;
        this.fileRiwayat = fileRiwayat;
        this.daftarAlat = new ArrayList<>();
        this.daftarPelanggan = new HashMap<>();
    }

    // ------------------------------------------------------------------
    //  Akses data (read-only agar enkapsulasi terjaga)
    // ------------------------------------------------------------------

    /** @return daftar alat yang tidak dapat dimodifikasi dari luar */
    public List<AlatCamping> getDaftarAlat() {
        return Collections.unmodifiableList(daftarAlat);
    }

    /** @return daftar pelanggan terurut berdasarkan ID, tidak dapat dimodifikasi dari luar */
    public List<Pelanggan> getDaftarPelanggan() {
        ArrayList<Pelanggan> salinan = new ArrayList<>(daftarPelanggan.values());
        salinan.sort((a, b) -> a.getIdPelanggan().compareToIgnoreCase(b.getIdPelanggan()));
        return Collections.unmodifiableList(salinan);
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

    public boolean isKodeAlatTerdaftar(String kode) {
        return temukanAlat(kode) != null;
    }

    public boolean isIdPelangganTerdaftar(String id) {
        return id != null && daftarPelanggan.containsKey(id.trim().toUpperCase());
    }

    /**
     * @throws DataPenyewaanException jika kode alat tidak terdaftar
     */
    public AlatCamping cariAlat(String kode) throws DataPenyewaanException {
        AlatCamping alat = temukanAlat(kode);
        if (alat == null) {
            throw new DataPenyewaanException("Alat dengan kode " + kode + " tidak ditemukan.");
        }
        return alat;
    }

    /**
     * @throws DataPenyewaanException jika ID pelanggan tidak terdaftar
     */
    public Pelanggan cariPelanggan(String id) throws DataPenyewaanException {
        Pelanggan pelanggan = (id == null) ? null : daftarPelanggan.get(id.trim().toUpperCase());
        if (pelanggan == null) {
            throw new DataPenyewaanException("Pelanggan dengan ID " + id + " tidak ditemukan.");
        }
        return pelanggan;
    }

    /**
     * Mencari alat berdasarkan kata kunci (nama atau kode) dan jenis.
     *
     * @param keyword kata kunci; null atau kosong berarti semua
     * @param jenis   nama jenis (mis. "Tenda") atau {@link #FILTER_SEMUA}
     * @return daftar alat yang cocok
     */
    public List<AlatCamping> cariAlatFilter(String keyword, String jenis) {
        String kunci = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<AlatCamping> hasil = new ArrayList<>();

        for (AlatCamping alat : daftarAlat) {
            boolean cocokJenis = jenis == null || FILTER_SEMUA.equals(jenis)
                    || alat.getJenis().equalsIgnoreCase(jenis);
            boolean cocokKata = kunci.isEmpty()
                    || alat.getNamaAlat().toLowerCase().contains(kunci)
                    || alat.getKodeAlat().toLowerCase().contains(kunci);
            if (cocokJenis && cocokKata) {
                hasil.add(alat);
            }
        }
        return hasil;
    }

    // ------------------------------------------------------------------
    //  Aturan bisnis
    // ------------------------------------------------------------------

    /**
     * Menambahkan alat baru.
     *
     * @throws DataPenyewaanException jika alat null atau kode sudah digunakan
     * @throws IOException            jika riwayat gagal ditulis
     */
    public void tambahAlat(AlatCamping alat) throws DataPenyewaanException, IOException {
        if (alat == null) {
            throw new DataPenyewaanException("Objek alat tidak boleh null.");
        }
        if (isKodeAlatTerdaftar(alat.getKodeAlat())) {
            throw new DataPenyewaanException("Kode alat " + alat.getKodeAlat() + " sudah digunakan.");
        }
        daftarAlat.add(alat);
        catatAktivitas("Alat baru ditambahkan: " + alat.getNamaAlat() + " dengan kode " + alat.getKodeAlat());
    }

    /**
     * @throws DataPenyewaanException jika kode tidak ditemukan
     * @throws IOException            jika riwayat gagal ditulis
     */
    public void hapusAlat(String kode) throws DataPenyewaanException, IOException {
        AlatCamping alat = cariAlat(kode);
        daftarAlat.remove(alat);
        catatAktivitas("Alat dihapus: " + alat.getNamaAlat() + " (" + alat.getKodeAlat() + ")");
    }

    /**
     * @throws DataPenyewaanException   jika kode tidak ditemukan
     * @throws IllegalArgumentException jika stok baru di luar batas
     * @throws IOException              jika riwayat gagal ditulis
     */
    public void ubahStok(String kode, int stokBaru) throws DataPenyewaanException, IOException {
        AlatCamping alat = cariAlat(kode);
        alat.setStok(stokBaru);
        catatAktivitas("Stok " + alat.getNamaAlat() + " diubah menjadi " + stokBaru);
    }

    /**
     * @throws DataPenyewaanException jika pelanggan null atau ID sudah terdaftar
     * @throws IOException            jika riwayat gagal ditulis
     */
    public void tambahPelanggan(Pelanggan pelanggan) throws DataPenyewaanException, IOException {
        if (pelanggan == null) {
            throw new DataPenyewaanException("Objek pelanggan tidak boleh null.");
        }
        if (isIdPelangganTerdaftar(pelanggan.getIdPelanggan())) {
            throw new DataPenyewaanException("ID pelanggan " + pelanggan.getIdPelanggan() + " sudah terdaftar.");
        }
        daftarPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
        catatAktivitas("Pelanggan baru ditambahkan: " + pelanggan.getNama()
                + " dengan ID " + pelanggan.getIdPelanggan());
    }

    /**
     * Memproses transaksi penyewaan dan mencatatnya ke riwayat.
     *
     * @return struk transaksi
     * @throws DataPenyewaanException jika pelanggan/alat tidak ditemukan atau aturan sewa dilanggar
     * @throws IOException            jika riwayat gagal ditulis
     */
    public String sewaAlat(String idPelanggan, String kodeAlat, LocalDate tanggal, int durasiHari)
            throws DataPenyewaanException, IOException {
        Pelanggan pelanggan = cariPelanggan(idPelanggan);
        AlatCamping alat = cariAlat(kodeAlat);

        String struk = TransaksiPenyewaan.proses(pelanggan, alat, tanggal, durasiHari);

        catatAktivitas("Pelanggan " + pelanggan.getNama() + " menyewa " + alat.getNamaAlat()
                + " mulai " + tanggal + " selama " + durasiHari + " hari. Sisa stok: " + alat.getStok());
        return struk;
    }

    /** Mengisi data contoh untuk penggunaan pertama kali. */
    public void isiDataContoh() throws IOException {
        daftarAlat.add(new Tenda("T001", "Tenda Dome", 50000, 5, 4));
        daftarAlat.add(new Kompor("K001", "Kompor Portable", 20000, 3, "Gas"));
        daftarAlat.add(new Carrier("C001", "Carrier Gunung", 30000, 4, 60));
        daftarAlat.add(new Matras("M001", "Matras Camping", 10000, 8, "Aluminium"));

        tambahLangsung(new Pelanggan("P001", "Budi", "budi@mail.com", "081234567890"));
        tambahLangsung(new Pelanggan("P002", "Siti", "siti@mail.com", "081298765432"));
        tambahLangsung(new Pelanggan("P003", "Andi", "andi@mail.com", "085212345678"));

        catatAktivitas("Sistem rental dibuat dengan data awal.");
    }

    // ------------------------------------------------------------------
    //  Persistensi (File I/O sebagai pengganti database)
    // ------------------------------------------------------------------

    /**
     * Menambahkan satu baris ke riwayat aktivitas (.txt).
     *
     * @throws IOException jika berkas tidak dapat ditulis
     */
    public void catatAktivitas(String aktivitas) throws IOException {
        try (FileWriter penulis = new FileWriter(fileRiwayat, true)) {
            penulis.write(aktivitas + System.lineSeparator());
        }
    }

    /** @return isi riwayat aktivitas, atau pesan jika berkas belum ada / gagal dibaca */
    public String bacaRiwayatTeks() {
        File berkas = new File(fileRiwayat);
        if (!berkas.exists()) {
            return "File riwayat belum tersedia.";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner pembaca = new Scanner(berkas)) {
            while (pembaca.hasNextLine()) {
                sb.append(pembaca.nextLine()).append("\n");
            }
        } catch (IOException e) {
            return "Gagal membaca file riwayat: " + e.getMessage();
        }
        return sb.length() == 0 ? "Riwayat masih kosong." : sb.toString();
    }

    /**
     * Menyimpan seluruh data (serialization) ke berkas .dat.
     *
     * @throws IOException jika gagal menulis berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream keluaran = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            keluaran.writeObject(daftarAlat);
            keluaran.writeObject(daftarPelanggan);
        }
    }

    /**
     * Memuat data (deserialization) dari berkas .dat jika ada.
     *
     * @return true jika berkas ditemukan dan dimuat; false jika berkas belum ada
     * @throws IOException            jika berkas rusak atau tidak dapat dibaca
     * @throws ClassNotFoundException jika class pada berkas tidak dikenali
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() throws IOException, ClassNotFoundException {
        File berkas = new File(fileDatabase);
        if (!berkas.exists()) {
            return false;
        }
        try (ObjectInputStream masukan = new ObjectInputStream(new FileInputStream(berkas))) {
            ArrayList<AlatCamping> alatBaru = (ArrayList<AlatCamping>) masukan.readObject();
            HashMap<String, Pelanggan> pelangganBaru = (HashMap<String, Pelanggan>) masukan.readObject();
            this.daftarAlat = alatBaru;          // diganti setelah kedua objek berhasil dibaca
            this.daftarPelanggan = pelangganBaru;
        }
        return true;
    }

    // ------------------------------------------------------------------
    //  Helper privat
    // ------------------------------------------------------------------
    private AlatCamping temukanAlat(String kode) {
        if (kode == null) {
            return null;
        }
        for (AlatCamping alat : daftarAlat) {
            if (alat.getKodeAlat().equalsIgnoreCase(kode.trim())) {
                return alat;
            }
        }
        return null;
    }

    private void tambahLangsung(Pelanggan pelanggan) {
        daftarPelanggan.put(pelanggan.getIdPelanggan(), pelanggan);
    }
}
