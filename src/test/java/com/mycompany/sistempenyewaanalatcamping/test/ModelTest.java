/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.test;

/**
 *
 * @author sefir
 */

import com.mycompany.sistempenyewaanalatcamping.model.*;
import java.io.File;
import java.time.LocalDate;

/**
 * Pengujian unit dan integrasi lapisan Model tanpa membuka GUI JavaFX.
 * Jalankan dengan opsi VM {@code -ea} (Enable Assertions).
 */
public class ModelTest {

    private static final String FILE_DB_UJI = "uji_rental.dat";
    private static final String FILE_LOG_UJI = "uji_riwayat.txt";

    private static int jumlahLulus = 0;
    private static int jumlahGagal = 0;

    @FunctionalInterface
    private interface Uji {
        void jalankan() throws Exception;
    }

    public static void main(String[] args) {
        boolean assertAktif = false;
        assert assertAktif = true;
        if (!assertAktif) {
            System.out.println("PERINGATAN: assert tidak aktif. Jalankan dengan opsi VM -ea!");
        }

        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST SISTEM PENYEWAAN ALAT CAMPING ===");
        bersihkanBerkasUji();

        // ---------- Positive ----------
        uji("TC-01 (Positive)", "Pembuatan objek Tenda valid", () -> {
            Tenda tenda = new Tenda("t010", "Tenda Uji", 50000, 3, 4);
            assert "T010".equals(tenda.getKodeAlat()) : "Kode harus dinormalisasi menjadi huruf kapital";
            assert "Tenda".equals(tenda.getJenis()) : "Jenis tidak sesuai";
            assert tenda.getKapasitas() == 4 : "Kapasitas tidak sesuai";
        });

        uji("TC-02 (Positive)", "Transaksi sewa mengurangi stok dan menghitung total biaya", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Tenda("T001", "Tenda Dome", 50000, 3, 4));
            rental.tambahPelanggan(new Pelanggan("P001", "Budi", "budi@mail.com", "081234567890"));

            String struk = rental.sewaAlat("P001", "T001", LocalDate.now(), 3);
            assert rental.cariAlat("T001").getStok() == 2 : "Stok seharusnya berkurang menjadi 2";
            assert struk.contains("150000") : "Total biaya seharusnya Rp150000";
        });

        // ---------- Negative (validasi domain) ----------
        uji("TC-03 (Negative)", "Harga sewa 0 ditolak", () ->
                harusMelempar(IllegalArgumentException.class,
                        () -> new Tenda("T011", "Tenda Murah", 0, 3, 4)));

        uji("TC-04 (Negative)", "Format kode alat salah ditolak", () ->
                harusMelempar(IllegalArgumentException.class,
                        () -> new Kompor("XYZ", "Kompor Uji", 10000, 3, "Gas")));

        uji("TC-05 (Negative)", "Kapasitas tenda di luar batas ditolak", () ->
                harusMelempar(IllegalArgumentException.class,
                        () -> new Tenda("T012", "Tenda Raksasa", 50000, 3, Tenda.KAPASITAS_MAKSIMAL + 1)));

        uji("TC-06 (Negative)", "Email dan ID pelanggan tidak valid ditolak", () -> {
            harusMelempar(IllegalArgumentException.class,
                    () -> new Pelanggan("P002", "Siti", "email-salah", "081298765432"));
            harusMelempar(IllegalArgumentException.class,
                    () -> new Pelanggan("X99", "Siti", null, null));
        });

        // ---------- Negative (aturan bisnis di Model) ----------
        uji("TC-07 (Negative)", "Kode alat duplikat ditolak", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Matras("M001", "Matras A", 10000, 5, "Aluminium"));
            harusMelempar(DataPenyewaanException.class,
                    () -> rental.tambahAlat(new Matras("m001", "Matras B", 12000, 2, "Busa")));
        });

        uji("TC-08 (Negative)", "Sewa ditolak saat stok habis", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Carrier("C001", "Carrier 60L", 30000, 1, 60));
            rental.tambahPelanggan(new Pelanggan("P001", "Budi"));
            rental.sewaAlat("P001", "C001", LocalDate.now(), 1);
            harusMelempar(DataPenyewaanException.class,
                    () -> rental.sewaAlat("P001", "C001", LocalDate.now(), 1));
        });

        uji("TC-09 (Negative)", "Sewa ditolak untuk alat nonaktif", () -> {
            RentalAlatCamping rental = buatModelUji();
            Tenda tenda = new Tenda("T020", "Tenda Perawatan", 50000, 5, 4);
            tenda.setNonaktif(true);
            rental.tambahAlat(tenda);
            rental.tambahPelanggan(new Pelanggan("P001", "Budi"));
            harusMelempar(DataPenyewaanException.class,
                    () -> rental.sewaAlat("P001", "T020", LocalDate.now(), 2));
            assert tenda.getStok() == 5 : "Stok tidak boleh berubah saat transaksi ditolak";
        });

        uji("TC-10 (Negative)", "Durasi sewa di luar rentang ditolak", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Tenda("T030", "Tenda Uji", 50000, 5, 4));
            rental.tambahPelanggan(new Pelanggan("P001", "Budi"));
            harusMelempar(DataPenyewaanException.class, () -> rental.sewaAlat(
                    "P001", "T030", LocalDate.now(), TransaksiPenyewaan.DURASI_MAKSIMAL + 1));
        });

        uji("TC-11 (Negative)", "Pelanggan tidak terdaftar ditolak", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Tenda("T040", "Tenda Uji", 50000, 5, 4));
            harusMelempar(DataPenyewaanException.class,
                    () -> rental.sewaAlat("P999", "T040", LocalDate.now(), 1));
        });

        // ---------- Enkapsulasi ----------
        uji("TC-12 (Encapsulation)", "Daftar alat read-only dan jumlah alat akurat", () -> {
            RentalAlatCamping rental = buatModelUji();
            rental.tambahAlat(new Tenda("T050", "Tenda Uji", 50000, 5, 4));
            assert rental.getJumlahAlat() == 1 : "Jumlah alat seharusnya 1";
            harusMelempar(UnsupportedOperationException.class,
                    () -> rental.getDaftarAlat().clear());
            assert rental.getJumlahAlat() == 1 : "Isi daftar tidak boleh berubah dari luar";
        });

        // ---------- Integration: File I/O ----------
        uji("TC-13 (Integration)", "Persistensi File I/O (.dat dan .txt)", () -> {
            RentalAlatCamping simpan = buatModelUji();
            simpan.tambahAlat(new Kompor("K001", "Kompor Uji", 20000, 3, "Gas"));
            simpan.tambahPelanggan(new Pelanggan("P001", "Budi", "budi@mail.com", "081234567890"));
            simpan.sewaAlat("P001", "K001", LocalDate.now(), 2);
            simpan.simpanDataKeFile();

            RentalAlatCamping muat = buatModelUji();
            assert muat.muatDataDariFile() : "Berkas seharusnya ditemukan";
            assert muat.getJumlahAlat() == 1 : "Alat gagal dimuat";
            assert muat.getJumlahPelanggan() == 1 : "Pelanggan gagal dimuat";
            assert muat.cariAlat("K001").getStok() == 2 : "Stok terakhir tidak dipulihkan";
            assert muat.bacaRiwayatTeks().contains("Budi") : "Riwayat tidak tercatat";
        });

        uji("TC-14 (Integration)", "Muat data saat berkas belum ada mengembalikan false", () -> {
            bersihkanBerkasUji();
            assert !buatModelUji().muatDataDariFile() : "Seharusnya false karena berkas belum ada";
        });

        bersihkanBerkasUji();
        System.out.println("=== HASIL: " + jumlahLulus + " PASS, " + jumlahGagal + " FAIL ===");
        if (jumlahGagal > 0) {
            System.exit(1);
        }
    }

    private static RentalAlatCamping buatModelUji() {
        return new RentalAlatCamping(FILE_DB_UJI, FILE_LOG_UJI);
    }

    private static void bersihkanBerkasUji() {
        new File(FILE_DB_UJI).delete();
        new File(FILE_LOG_UJI).delete();
    }

    private static void uji(String id, String nama, Uji pengujian) {
        bersihkanBerkasUji();
        try {
            pengujian.jalankan();
            System.out.println("[PASS] " + id + ": " + nama);
            jumlahLulus++;
        } catch (Throwable e) {
            System.out.println("[FAIL] " + id + ": " + nama + " -> " + e);
            jumlahGagal++;
        }
    }

    private static void harusMelempar(Class<? extends Throwable> tipe, Uji aksi) throws Exception {
        try {
            aksi.jalankan();
        } catch (Throwable e) {
            if (tipe.isInstance(e)) {
                return;
            }
            throw new AssertionError("Diharapkan " + tipe.getSimpleName() + " tetapi muncul " + e);
        }
        throw new AssertionError("Diharapkan " + tipe.getSimpleName() + " tetapi tidak ada exception");
    }
}

