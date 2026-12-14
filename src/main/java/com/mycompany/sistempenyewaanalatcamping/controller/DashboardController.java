/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.controller;

/**
 *
 * @author sefir
 */

import com.mycompany.sistempenyewaanalatcamping.model.*;
import com.mycompany.sistempenyewaanalatcamping.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

/**
 * Controller untuk DashboardView.fxml. Tugasnya hanya: menerima event dari View,
 * memvalidasi format input untuk indikator visual, mendelegasikan pembuatan objek
 * dan aturan bisnis ke Model, lalu memperbarui View serta menampilkan Alert/Dialog.
 * Controller tidak berisi File I/O maupun perhitungan bisnis.
 */
public class DashboardController {

    // ---------- Konstanta (Introduce Constant) ----------
    private static final String STYLE_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";
    private static final String JENIS_TENDA = "Tenda";
    private static final String JENIS_KOMPOR = "Kompor";
    private static final String JENIS_CARRIER = "Carrier";
    private static final String JENIS_MATRAS = "Matras";
    private static final String ESTIMASI_KOSONG = "Estimasi biaya: -";
    private static final String ID_BTN_SIMPAN_ALAT = "btnSimpanAlat";
    private static final String ID_BTN_SIMPAN_PELANGGAN = "btnSimpanPelanggan";
    private static final String ID_BTN_PROSES_SEWA = "btnProsesSewa";
    private static final String PESAN_VALIDASI_GAGAL =
            "Terdapat isian yang belum valid. Periksa kolom bertanda merah.";
    private static final String PESAN_SALAH_TIPE =
            "Pastikan nilai numerik berupa angka yang valid.";
    private static final String PESAN_LOG_GAGAL =
            "Aksi berhasil, tetapi riwayat gagal dicatat: ";

    // ---------- Top & status ----------
    @FXML private Label lblPetugas;
    @FXML private Label lblStatus;

    // ---------- Tab Alat: form ----------
    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbTenda;
    @FXML private RadioButton rbKompor;
    @FXML private RadioButton rbCarrier;
    @FXML private RadioButton rbMatras;
    @FXML private TextField tfKode;
    @FXML private TextField tfNama;
    @FXML private TextField tfHarga;
    @FXML private TextField tfStok;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private DatePicker dpPengadaan;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkNonaktif;
    @FXML private Label lblErrKode;
    @FXML private Label lblErrNama;
    @FXML private Label lblErrHarga;
    @FXML private Label lblErrStok;
    @FXML private Label lblErrKhusus;
    @FXML private Label lblErrTanggal;

    // ---------- Tab Alat: daftar ----------
    @FXML private TextField tfCari;
    @FXML private ComboBox<String> cbFilter;
    @FXML private ListView<AlatCamping> lvAlat;

    // ---------- Tab Pelanggan ----------
    @FXML private TextField tfIdPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private TextField tfEmail;
    @FXML private TextField tfTelepon;
    @FXML private Label lblErrId;
    @FXML private Label lblErrNamaPel;
    @FXML private Label lblErrEmail;
    @FXML private Label lblErrTelepon;
    @FXML private ListView<Pelanggan> lvPelanggan;

    // ---------- Tab Transaksi ----------
    @FXML private ComboBox<Pelanggan> cbPelanggan;
    @FXML private ComboBox<AlatCamping> cbAlat;
    @FXML private DatePicker dpTanggalSewa;
    @FXML private TextField tfDurasi;
    @FXML private Label lblErrPelanggan;
    @FXML private Label lblErrAlat;
    @FXML private Label lblErrTglSewa;
    @FXML private Label lblErrDurasi;
    @FXML private Label lblEstimasi;
    @FXML private TextArea taHasil;

    // ---------- Tab Riwayat ----------
    @FXML private TextArea taRiwayat;

    // ---------- Model (disuntikkan) & callback ----------
    private RentalAlatCamping rental;
    private Runnable aksiLogout;

    // =====================================================
    //  INISIALISASI & INJEKSI MODEL
    // =====================================================
    @FXML
    public void initialize() {
        cbFilter.getItems().addAll(RentalAlatCamping.FILTER_SEMUA,
                JENIS_TENDA, JENIS_KOMPOR, JENIS_CARRIER, JENIS_MATRAS);
        cbFilter.setValue(RentalAlatCamping.FILTER_SEMUA);

        dpPengadaan.setValue(LocalDate.now());
        dpTanggalSewa.setValue(LocalDate.now());

        tgJenis.selectedToggleProperty().addListener(
                (obs, lama, baru) -> aturFieldKhusus(jenisTerpilih()));

        lvAlat.setCellFactory(lv -> new ListCell<AlatCamping>() {
            @Override
            protected void updateItem(AlatCamping alat, boolean kosong) {
                super.updateItem(alat, kosong);
                setText(kosong || alat == null ? null : alat.getRingkasan());
            }
        });
        lvPelanggan.setCellFactory(lv -> new ListCell<Pelanggan>() {
            @Override
            protected void updateItem(Pelanggan p, boolean kosong) {
                super.updateItem(p, kosong);
                setText(kosong || p == null ? null
                        : p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getEmail() + ")");
            }
        });
        cbPelanggan.setConverter(new StringConverter<Pelanggan>() {
            @Override
            public String toString(Pelanggan p) {
                return p == null ? "" : p.getIdPelanggan() + " - " + p.getNama();
            }

            @Override
            public Pelanggan fromString(String teks) {
                return null;
            }
        });
        cbAlat.setConverter(new StringConverter<AlatCamping>() {
            @Override
            public String toString(AlatCamping a) {
                return a == null ? "" : a.getKodeAlat() + " - " + a.getNamaAlat()
                        + " (stok " + a.getStok() + ")";
            }

            @Override
            public AlatCamping fromString(String teks) {
                return null;
            }
        });
    }

    /**
     * Dependency Injection: dipanggil aplikasi utama setelah FXML dimuat.
     *
     * @param rental      model yang dibagikan ke seluruh aplikasi
     * @param namaPetugas nama petugas yang sedang login
     * @param onLogout    aksi yang dijalankan saat petugas logout
     */
    public void initData(RentalAlatCamping rental, String namaPetugas, Runnable onLogout) {
        this.rental = rental;
        this.aksiLogout = onLogout;
        lblPetugas.setText("Petugas: " + namaPetugas);
        refreshSemua();
    }

    /** Menyimpan seluruh data ke berkas; juga dipakai oleh shortcut Ctrl+S. */
    public void simpanData() {
        try {
            rental.simpanDataKeFile();
            updateStatus("Data tersimpan ke data_rental.dat");
            DialogHelper.info("Data Tersimpan", "Seluruh data rental berhasil disimpan.");
        } catch (IOException e) {
            DialogHelper.error("Gagal Menyimpan", "Data gagal ditulis ke berkas: " + e.getMessage());
        }
    }

    // =====================================================
    //  NAVBAR
    // =====================================================
    @FXML
    private void handleInfoGudang(ActionEvent event) {
        DialogHelper.info("Informasi Gudang", rental.getInfoGudangTeks());
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        simpanData();
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean setuju = DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari akun petugas?",
                "Data akan disimpan sebelum kembali ke halaman login.");
        if (!setuju) {
            return;
        }
        try {
            rental.simpanDataKeFile();
            rental.catatAktivitas("Petugas logout.");
        } catch (IOException e) {
            DialogHelper.error("Peringatan", "Gagal menyimpan saat logout: " + e.getMessage());
        }
        aksiLogout.run();
    }

    // =====================================================
    //  TAB ALAT: EVENT
    // =====================================================

    // ActionEvent: dua tombol satu handler, dibedakan lewat event.getSource()
    @FXML
    private void handleAksiAlat(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        if (ID_BTN_SIMPAN_ALAT.equals(sumber.getId())) {
            simpanAlat();
        } else {
            resetFormAlat();
        }
    }

    // KeyEvent: Enter / Ctrl+S = simpan, Esc = reset
    @FXML
    private void handleShortcutForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER
                || (event.isControlDown() && event.getCode() == KeyCode.S)) {
            simpanAlat();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            resetFormAlat();
        }
    }

    // KeyEvent: menolak karakter non-angka dengan event.consume()
    @FXML
    private void handleHanyaAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && karakter.charAt(0) >= ' ' && !karakter.matches("\\d")) {
            event.consume();
        }
    }

    // KeyEvent: live search; Esc mereset pencarian
    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
            cbFilter.setValue(RentalAlatCamping.FILTER_SEMUA);
        }
        refreshAlat();
    }

    @FXML
    private void handleFilter(ActionEvent event) {
        refreshAlat();
    }

    @FXML
    private void handleResetCari(ActionEvent event) {
        tfCari.clear();
        cbFilter.setValue(RentalAlatCamping.FILTER_SEMUA);
        refreshAlat();
    }

    // MouseEvent: double-click = detail, klik kanan = ubah stok
    @FXML
    private void handleKlikAlat(MouseEvent event) {
        AlatCamping alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            return;
        }
        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            DialogHelper.info("Detail Alat", buatDetailAlat(alat));
        } else if (event.getButton() == MouseButton.SECONDARY) {
            ubahStok(alat);
        }
    }

    @FXML
    private void handleUbahStok(ActionEvent event) {
        AlatCamping alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            DialogHelper.warning("Pilih Alat", "Pilih salah satu alat pada daftar terlebih dahulu.");
            return;
        }
        ubahStok(alat);
    }

    @FXML
    private void handleHapusAlat(ActionEvent event) {
        AlatCamping alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            DialogHelper.warning("Pilih Alat", "Pilih salah satu alat pada daftar terlebih dahulu.");
            return;
        }
        if (!DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus data alat?",
                "Apakah Anda yakin ingin menghapus " + alat.getNamaAlat() + "?")) {
            return;
        }
        try {
            rental.hapusAlat(alat.getKodeAlat());
            DialogHelper.info("Terhapus", "Data alat telah dihapus.");
        } catch (DataPenyewaanException e) {
            DialogHelper.error("Gagal Menghapus", e.getMessage());
        } catch (IOException e) {
            DialogHelper.warning("Riwayat Gagal Dicatat", PESAN_LOG_GAGAL + e.getMessage());
        } finally {
            refreshAlat();
            refreshComboTransaksi();
        }
    }

    // =====================================================
    //  TAB ALAT: SIMPAN + VALIDASI (Extract Method)
    // =====================================================
    private void simpanAlat() {
        if (!validasiFormAlat()) {
            DialogHelper.warning("Validasi Gagal", PESAN_VALIDASI_GAGAL);
            return;
        }
        try {
            AlatCamping baru = buatAlatDariForm();   // validasi domain terjadi di konstruktor Model
            if (!DialogHelper.konfirmasi("Konfirmasi Simpan", "Simpan alat baru?",
                    baru.getJenis() + " " + baru.getNamaAlat() + " (" + baru.getKodeAlat()
                    + ") akan ditambahkan.")) {
                return;
            }
            rental.tambahAlat(baru);
            DialogHelper.info("Berhasil", "Alat " + baru.getNamaAlat() + " berhasil ditambahkan.");
            resetFormAlat();
        } catch (NumberFormatException e) {
            DialogHelper.error("Format Salah", PESAN_SALAH_TIPE);
        } catch (IllegalArgumentException | DataPenyewaanException e) {
            DialogHelper.error("Gagal Menyimpan", e.getMessage());
        } catch (IOException e) {
            DialogHelper.warning("Riwayat Gagal Dicatat", PESAN_LOG_GAGAL + e.getMessage());
            resetFormAlat();
        } finally {
            refreshAlat();
            refreshComboTransaksi();
        }
    }

    private boolean validasiFormAlat() {
        bersihkanErrorAlat();
        boolean valid = validasiKodeAlat();
        valid &= validasiNamaAlat();
        valid &= validasiAngka(tfHarga, lblErrHarga, "Harga sewa",
                AlatCamping.HARGA_SEWA_MINIMAL, AlatCamping.HARGA_SEWA_MAKSIMAL, false);
        valid &= validasiAngka(tfStok, lblErrStok, "Stok", 0, AlatCamping.STOK_MAKSIMAL, true);
        valid &= validasiAtributKhusus();
        valid &= validasiTanggalPengadaan();
        return valid;
    }

    private boolean validasiKodeAlat() {
        String kode = tfKode.getText().trim().toUpperCase();
        if (kode.isEmpty()) {
            setError(tfKode, lblErrKode, "Kode alat wajib diisi.");
        } else if (!kode.matches(AlatCamping.POLA_KODE)) {
            setError(tfKode, lblErrKode, "Format kode: 1 huruf + 3 angka (contoh: T002).");
        } else if (rental.isKodeAlatTerdaftar(kode)) {
            setError(tfKode, lblErrKode, "Kode alat sudah digunakan.");
        } else {
            return true;
        }
        return false;
    }

    private boolean validasiNamaAlat() {
        String nama = tfNama.getText().trim();
        if (nama.isEmpty()) {
            setError(tfNama, lblErrNama, "Nama alat wajib diisi.");
        } else if (nama.length() > AlatCamping.PANJANG_NAMA_MAKSIMAL) {
            setError(tfNama, lblErrNama,
                    "Nama alat maksimal " + AlatCamping.PANJANG_NAMA_MAKSIMAL + " karakter.");
        } else {
            return true;
        }
        return false;
    }

    private boolean validasiAtributKhusus() {
        String jenis = jenisTerpilih();
        if (JENIS_TENDA.equals(jenis)) {
            return validasiAngka(tfKhusus, lblErrKhusus, "Kapasitas tenda", 1, Tenda.KAPASITAS_MAKSIMAL, true);
        }
        if (JENIS_CARRIER.equals(jenis)) {
            return validasiAngka(tfKhusus, lblErrKhusus, "Kapasitas carrier", 1,
                    Carrier.KAPASITAS_MAKSIMAL_LITER, true);
        }
        String teks = tfKhusus.getText().trim();
        if (teks.isEmpty()) {
            setError(tfKhusus, lblErrKhusus, "Kolom ini wajib diisi.");
        } else if (!teks.matches(AlatCamping.POLA_TEKS_KHUSUS)) {
            setError(tfKhusus, lblErrKhusus, "Hanya huruf, 2-30 karakter.");
        } else {
            return true;
        }
        return false;
    }

    private boolean validasiTanggalPengadaan() {
        LocalDate tanggal = dpPengadaan.getValue();
        if (tanggal == null) {
            setError(dpPengadaan, lblErrTanggal, "Tanggal pengadaan wajib dipilih.");
        } else if (tanggal.isAfter(LocalDate.now())) {
            setError(dpPengadaan, lblErrTanggal, "Tanggal tidak boleh di masa depan.");
        } else {
            return true;
        }
        return false;
    }

    // Pembuatan objek didelegasikan ke konstruktor entitas (Model) - polymorphism
    private AlatCamping buatAlatDariForm() {
        String kode = tfKode.getText().trim();
        String nama = tfNama.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        int stok = Integer.parseInt(tfStok.getText().trim());
        String khusus = tfKhusus.getText().trim();

        AlatCamping alat;
        switch (jenisTerpilih()) {
            case JENIS_TENDA:
                alat = new Tenda(kode, nama, harga, stok, Integer.parseInt(khusus));
                break;
            case JENIS_CARRIER:
                alat = new Carrier(kode, nama, harga, stok, Integer.parseInt(khusus));
                break;
            case JENIS_KOMPOR:
                alat = new Kompor(kode, nama, harga, stok, khusus);
                break;
            default:
                alat = new Matras(kode, nama, harga, stok, khusus);
        }
        alat.setTanggalPengadaan(dpPengadaan.getValue());
        alat.setCatatan(taCatatan.getText());
        alat.setNonaktif(chkNonaktif.isSelected());
        return alat;
    }

    private String buatDetailAlat(AlatCamping alat) {
        StringBuilder sb = new StringBuilder(alat.getInfoTeks()).append("\n\n");
        if (alat instanceof DapatDisewakan) {
            sb.append("Dapat disewakan : Ya\n");
        }
        if (alat instanceof DapatDiperiksa) {
            sb.append("Dapat diperiksa : Ya -> ")
              .append(((DapatDiperiksa) alat).getPanduanPeriksaTeks());
        }
        return sb.toString();
    }

    // TextInputDialog + Optional
    private void ubahStok(AlatCamping alat) {
        Optional<String> hasil = DialogHelper.inputTeks("Ubah Stok",
                "Alat: " + alat.getNamaAlat(), "Masukkan stok baru:", String.valueOf(alat.getStok()));
        hasil.ifPresent(teks -> prosesUbahStok(alat, teks));
    }

    private void prosesUbahStok(AlatCamping alat, String teks) {
        try {
            int stokBaru = Integer.parseInt(teks.trim());
            rental.ubahStok(alat.getKodeAlat(), stokBaru);
            DialogHelper.info("Stok Diperbarui",
                    "Stok " + alat.getNamaAlat() + " sekarang " + stokBaru + ".");
        } catch (NumberFormatException e) {
            DialogHelper.error("Input Tidak Valid", "Stok harus berupa bilangan bulat.");
        } catch (IllegalArgumentException | DataPenyewaanException e) {
            DialogHelper.error("Gagal Mengubah Stok", e.getMessage());
        } catch (IOException e) {
            DialogHelper.warning("Riwayat Gagal Dicatat", PESAN_LOG_GAGAL + e.getMessage());
        } finally {
            refreshAlat();
            refreshComboTransaksi();
        }
    }

    private void resetFormAlat() {
        tfKode.clear();
        tfNama.clear();
        tfHarga.clear();
        tfStok.clear();
        tfKhusus.clear();
        taCatatan.clear();
        chkNonaktif.setSelected(false);
        dpPengadaan.setValue(LocalDate.now());
        rbTenda.setSelected(true);
        bersihkanErrorAlat();
    }

    private void bersihkanErrorAlat() {
        hapusError(tfKode, lblErrKode);
        hapusError(tfNama, lblErrNama);
        hapusError(tfHarga, lblErrHarga);
        hapusError(tfStok, lblErrStok);
        hapusError(tfKhusus, lblErrKhusus);
        hapusError(dpPengadaan, lblErrTanggal);
    }

    private void aturFieldKhusus(String jenis) {
        switch (jenis) {
            case JENIS_TENDA:
                setPetunjukKhusus("Kapasitas (orang):", "Contoh: 4");
                break;
            case JENIS_KOMPOR:
                setPetunjukKhusus("Jenis bahan bakar:", "Contoh: Gas");
                break;
            case JENIS_CARRIER:
                setPetunjukKhusus("Kapasitas (liter):", "Contoh: 60");
                break;
            default:
                setPetunjukKhusus("Jenis matras:", "Contoh: Aluminium");
        }
    }

    private void setPetunjukKhusus(String label, String prompt) {
        lblKhusus.setText(label);
        tfKhusus.setPromptText(prompt);
        tfKhusus.clear();
        hapusError(tfKhusus, lblErrKhusus);
    }

    private String jenisTerpilih() {
        Toggle terpilih = tgJenis.getSelectedToggle();
        return terpilih == null ? JENIS_TENDA : ((RadioButton) terpilih).getText();
    }

    private void refreshAlat() {
        lvAlat.getItems().setAll(rental.cariAlatFilter(tfCari.getText(), cbFilter.getValue()));
        updateStatus("Menampilkan " + lvAlat.getItems().size() + " alat");
    }

    // =====================================================
    //  TAB PELANGGAN
    // =====================================================
    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        if (ID_BTN_SIMPAN_PELANGGAN.equals(sumber.getId())) {
            simpanPelanggan();
        } else {
            resetFormPelanggan();
        }
    }

    @FXML
    private void handleShortcutPelanggan(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            simpanPelanggan();
        } else if (event.getCode() == KeyCode.ESCAPE) {
            resetFormPelanggan();
        }
    }

    @FXML
    private void handleKlikPelanggan(MouseEvent event) {
        Pelanggan p = lvPelanggan.getSelectionModel().getSelectedItem();
        if (p != null && event.getClickCount() == 2) {
            DialogHelper.info("Detail Pelanggan", p.getInfoTeks());
        }
    }

    private void simpanPelanggan() {
        if (!validasiFormPelanggan()) {
            DialogHelper.warning("Validasi Gagal", PESAN_VALIDASI_GAGAL);
            return;
        }
        try {
            Pelanggan baru = new Pelanggan(tfIdPelanggan.getText(), tfNamaPelanggan.getText(),
                    tfEmail.getText(), tfTelepon.getText());
            rental.tambahPelanggan(baru);
            DialogHelper.info("Berhasil", "Pelanggan " + baru.getNama() + " berhasil ditambahkan.");
            resetFormPelanggan();
        } catch (IllegalArgumentException | DataPenyewaanException e) {
            DialogHelper.error("Gagal Menyimpan", e.getMessage());
        } catch (IOException e) {
            DialogHelper.warning("Riwayat Gagal Dicatat", PESAN_LOG_GAGAL + e.getMessage());
            resetFormPelanggan();
        } finally {
            refreshPelanggan();
            refreshComboTransaksi();
        }
    }

    private boolean validasiFormPelanggan() {
        bersihkanErrorPelanggan();
        boolean valid = validasiIdPelanggan();
        valid &= validasiPola(tfNamaPelanggan, lblErrNamaPel, "Nama",
                Pelanggan.POLA_NAMA, "Nama hanya huruf, 3-40 karakter.");
        valid &= validasiPola(tfEmail, lblErrEmail, "Email",
                Pelanggan.POLA_EMAIL, "Format email tidak valid (contoh: nama@domain.com).");
        valid &= validasiPola(tfTelepon, lblErrTelepon, "No. telepon",
                Pelanggan.POLA_TELEPON, "Harus diawali 08 dan 10-13 digit.");
        return valid;
    }

    private boolean validasiIdPelanggan() {
        String id = tfIdPelanggan.getText().trim().toUpperCase();
        if (id.isEmpty()) {
            setError(tfIdPelanggan, lblErrId, "ID pelanggan wajib diisi.");
        } else if (!id.matches(Pelanggan.POLA_ID)) {
            setError(tfIdPelanggan, lblErrId, "Format ID: huruf P + 3 angka (contoh: P004).");
        } else if (rental.isIdPelangganTerdaftar(id)) {
            setError(tfIdPelanggan, lblErrId, "ID pelanggan sudah terdaftar.");
        } else {
            return true;
        }
        return false;
    }

    // Validasi kehadiran + pola regex yang dipakai ulang oleh beberapa field
    private boolean validasiPola(TextField field, Label err, String namaField,
            String pola, String pesanFormat) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            setError(field, err, namaField + " wajib diisi.");
            return false;
        }
        if (!teks.matches(pola)) {
            setError(field, err, pesanFormat);
            return false;
        }
        return true;
    }

    private void resetFormPelanggan() {
        tfIdPelanggan.clear();
        tfNamaPelanggan.clear();
        tfEmail.clear();
        tfTelepon.clear();
        bersihkanErrorPelanggan();
    }

    private void bersihkanErrorPelanggan() {
        hapusError(tfIdPelanggan, lblErrId);
        hapusError(tfNamaPelanggan, lblErrNamaPel);
        hapusError(tfEmail, lblErrEmail);
        hapusError(tfTelepon, lblErrTelepon);
    }

    private void refreshPelanggan() {
        lvPelanggan.getItems().setAll(rental.getDaftarPelanggan());
    }

    // =====================================================
    //  TAB TRANSAKSI
    // =====================================================
    @FXML
    private void handleAksiTransaksi(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        if (ID_BTN_PROSES_SEWA.equals(sumber.getId())) {
            prosesSewa();
        } else {
            resetFormTransaksi();
        }
    }

    @FXML
    private void handleAlatDipilih(ActionEvent event) {
        hitungEstimasi();
    }

    @FXML
    private void handleDurasiDiketik(KeyEvent event) {
        hitungEstimasi();
    }

    private void hitungEstimasi() {
        AlatCamping alat = cbAlat.getValue();
        try {
            int hari = Integer.parseInt(tfDurasi.getText().trim());
            lblEstimasi.setText(alat == null || hari < TransaksiPenyewaan.DURASI_MINIMAL
                    ? ESTIMASI_KOSONG
                    : "Estimasi biaya: Rp" + String.format("%.0f",
                            TransaksiPenyewaan.hitungTotalBiaya(alat, hari)));
        } catch (NumberFormatException e) {
            lblEstimasi.setText(ESTIMASI_KOSONG);
        }
    }

    private void prosesSewa() {
        if (!validasiFormTransaksi()) {
            DialogHelper.warning("Validasi Gagal", PESAN_VALIDASI_GAGAL);
            return;
        }
        Pelanggan pelanggan = cbPelanggan.getValue();
        AlatCamping alat = cbAlat.getValue();

        try {
            int durasi = Integer.parseInt(tfDurasi.getText().trim());
            if (!DialogHelper.konfirmasi("Konfirmasi Transaksi", "Proses penyewaan?",
                    pelanggan.getNama() + " menyewa " + alat.getNamaAlat()
                    + " selama " + durasi + " hari.")) {
                return;
            }
            String struk = rental.sewaAlat(pelanggan.getIdPelanggan(), alat.getKodeAlat(),
                    dpTanggalSewa.getValue(), durasi);
            taHasil.setText(struk);
            DialogHelper.info("Transaksi Berhasil",
                    "Penyewaan " + alat.getNamaAlat() + " berhasil dicatat.");
            resetFormTransaksi();
        } catch (NumberFormatException e) {
            DialogHelper.error("Format Salah", PESAN_SALAH_TIPE);
        } catch (DataPenyewaanException | IllegalArgumentException e) {
            taHasil.setText("ERROR: " + e.getMessage());
            DialogHelper.error("Transaksi Gagal", e.getMessage());
        } catch (IOException e) {
            DialogHelper.warning("Riwayat Gagal Dicatat", PESAN_LOG_GAGAL + e.getMessage());
            resetFormTransaksi();
        } finally {
            refreshAlat();
            refreshComboTransaksi();
        }
    }

    private boolean validasiFormTransaksi() {
        bersihkanErrorTransaksi();
        boolean valid = true;

        if (cbPelanggan.getValue() == null) {
            setError(cbPelanggan, lblErrPelanggan, "Pilih pelanggan terlebih dahulu.");
            valid = false;
        }
        if (cbAlat.getValue() == null) {
            setError(cbAlat, lblErrAlat, "Pilih alat terlebih dahulu.");
            valid = false;
        }
        LocalDate tanggal = dpTanggalSewa.getValue();
        if (tanggal == null) {
            setError(dpTanggalSewa, lblErrTglSewa, "Tanggal sewa wajib dipilih.");
            valid = false;
        } else if (tanggal.isBefore(LocalDate.now())) {
            setError(dpTanggalSewa, lblErrTglSewa, "Tanggal sewa tidak boleh sebelum hari ini.");
            valid = false;
        }
        valid &= validasiAngka(tfDurasi, lblErrDurasi, "Durasi",
                TransaksiPenyewaan.DURASI_MINIMAL, TransaksiPenyewaan.DURASI_MAKSIMAL, true);
        return valid;
    }

    private void resetFormTransaksi() {
        cbPelanggan.setValue(null);
        cbAlat.setValue(null);
        dpTanggalSewa.setValue(LocalDate.now());
        tfDurasi.clear();
        lblEstimasi.setText(ESTIMASI_KOSONG);
        bersihkanErrorTransaksi();
    }

    private void bersihkanErrorTransaksi() {
        hapusError(cbPelanggan, lblErrPelanggan);
        hapusError(cbAlat, lblErrAlat);
        hapusError(dpTanggalSewa, lblErrTglSewa);
        hapusError(tfDurasi, lblErrDurasi);
    }

    private void refreshComboTransaksi() {
        cbPelanggan.getItems().setAll(rental.getDaftarPelanggan());
        cbAlat.getItems().setAll(rental.getDaftarAlat());
    }

    // =====================================================
    //  TAB RIWAYAT
    // =====================================================
    @FXML
    private void handleMuatRiwayat(ActionEvent event) {
        taRiwayat.setText(rental.bacaRiwayatTeks());
        updateStatus("Riwayat dimuat ulang");
    }

    // ChoiceDialog + Optional
    @FXML
    private void handleFilterRiwayat(ActionEvent event) {
        Optional<String> pilihan = DialogHelper.pilih("Filter Riwayat",
                "Saring catatan aktivitas", "Tampilkan yang memuat:",
                Arrays.asList(RentalAlatCamping.FILTER_SEMUA, "login", "menyewa",
                        "ditambahkan", "dihapus", "logout"),
                RentalAlatCamping.FILTER_SEMUA);
        pilihan.ifPresent(this::tampilkanRiwayatTersaring);
    }

    private void tampilkanRiwayatTersaring(String kataKunci) {
        String semua = rental.bacaRiwayatTeks();
        if (RentalAlatCamping.FILTER_SEMUA.equals(kataKunci)) {
            taRiwayat.setText(semua);
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (String baris : semua.split("\n")) {
            if (baris.toLowerCase().contains(kataKunci.toLowerCase())) {
                sb.append(baris).append("\n");
            }
        }
        taRiwayat.setText(sb.length() == 0 ? "Tidak ada catatan yang cocok." : sb.toString());
        updateStatus("Riwayat difilter: " + kataKunci);
    }

    // =====================================================
    //  HELPER BERSAMA
    // =====================================================
    private void refreshSemua() {
        refreshAlat();
        refreshPelanggan();
        refreshComboTransaksi();
        taRiwayat.setText(rental.bacaRiwayatTeks());
    }

    // Validasi tipe data + rentang nilai, dipakai ulang oleh banyak field
    private boolean validasiAngka(TextField field, Label err, String namaField,
            double min, double max, boolean bulat) {
        String teks = field.getText().trim();
        if (teks.isEmpty()) {
            setError(field, err, namaField + " wajib diisi.");
            return false;
        }
        try {
            double nilai = bulat ? Integer.parseInt(teks) : Double.parseDouble(teks);
            if (!(nilai >= min && nilai <= max)) {
                setError(field, err, namaField + " harus antara "
                        + String.format("%.0f", min) + " dan " + String.format("%.0f", max) + ".");
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            setError(field, err, namaField
                    + (bulat ? " harus berupa bilangan bulat." : " harus berupa angka."));
            return false;
        }
    }

    private void setError(Control kontrol, Label label, String pesan) {
        kontrol.setStyle(STYLE_ERROR);
        label.setText(pesan);
    }

    private void hapusError(Control kontrol, Label label) {
        kontrol.setStyle("");
        label.setText("");
    }

    private void updateStatus(String pesan) {
        lblStatus.setText(pesan + "  |  Total alat: " + rental.getJumlahAlat()
                + "  |  Total pelanggan: " + rental.getJumlahPelanggan());
    }
}
