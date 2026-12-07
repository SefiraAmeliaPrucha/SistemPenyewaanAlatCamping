/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;

/**
 *
 * @author sefir
 */

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.util.StringConverter;

/**
 * Modul 14: Controller untuk DashboardView.fxml.
 * Berisi binding @FXML, initialize(), event handling (dengan parameter event),
 * validasi input, error handling (try-catch), serta pemanggilan Alert/Dialog.
 */
public class DashboardController {

    private static final String STYLE_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";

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

    // ---------- Data & callback dari main class ----------
    private RentalAlatCamping rental;
    private Runnable aksiLogout;

    // =====================================================
    //  INISIALISASI (dipanggil otomatis setelah injeksi @FXML)
    // =====================================================
    @FXML
    public void initialize() {
        cbFilter.getItems().addAll("Semua", "Tenda", "Kompor", "Carrier", "Matras");
        cbFilter.setValue("Semua");

        dpPengadaan.setValue(LocalDate.now());
        dpTanggalSewa.setValue(LocalDate.now());

        // Label dan petunjuk isian khusus berubah mengikuti RadioButton
        tgJenis.selectedToggleProperty().addListener((obs, lama, baru) -> {
            if (baru == null) {
                return;
            }
            switch (jenisTerpilih()) {
                case "Tenda":
                    aturFieldKhusus("Kapasitas (orang):", "Contoh: 4");
                    break;
                case "Kompor":
                    aturFieldKhusus("Jenis bahan bakar:", "Contoh: Gas");
                    break;
                case "Carrier":
                    aturFieldKhusus("Kapasitas (liter):", "Contoh: 60");
                    break;
                default:
                    aturFieldKhusus("Jenis matras:", "Contoh: Aluminium");
            }
        });

        // Tampilan baris pada ListView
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
                        : p.getIdPelanggan() + " - " + p.getNama()
                        + (p.getEmail() != null ? " (" + p.getEmail() + ")" : ""));
            }
        });

        // Tampilan teks pada ComboBox transaksi
        cbPelanggan.setConverter(new StringConverter<Pelanggan>() {
            @Override
            public String toString(Pelanggan p) {
                return p == null ? "" : p.getIdPelanggan() + " - " + p.getNama();
            }

            @Override
            public Pelanggan fromString(String s) {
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
            public AlatCamping fromString(String s) {
                return null;
            }
        });
    }

    // Dipanggil dari main class setelah FXML dimuat
    public void inisialisasi(RentalAlatCamping rental, Runnable aksiLogout) {
        this.rental = rental;
        this.aksiLogout = aksiLogout;
    }

    public void setPetugas(String petugas) {
        lblPetugas.setText("Petugas: " + petugas);
    }

    public void refreshSemua() {
        refreshAlat();
        refreshPelanggan();
        refreshComboTransaksi();
        taRiwayat.setText(rental.getRiwayatTeks());
    }

    // =====================================================
    //  EVENT HANDLING: tombol navbar (ActionEvent)
    // =====================================================
    @FXML
    private void handleInfoGudang(ActionEvent event) {
        DialogHelper.info("Informasi Gudang", rental.getInfoGudangTeks());
    }

    @FXML
    private void handleSimpanData(ActionEvent event) {
        rental.simpanData();
        updateStatus("Data tersimpan ke data_rental.dat");
        DialogHelper.info("Data Tersimpan", "Seluruh data rental berhasil disimpan ke data_rental.dat.");
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        boolean ya = DialogHelper.konfirmasi("Konfirmasi Logout", "Keluar dari akun petugas?",
                "Data akan disimpan sebelum kembali ke halaman login.");
        if (ya) {
            rental.simpanData();
            rental.catatAktivitas("Petugas logout.");
            aksiLogout.run();
        }
    }

    // =====================================================
    //  TAB ALAT: EVENT + VALIDASI + ERROR HANDLING
    // =====================================================

    // ActionEvent: satu handler untuk dua tombol, dibedakan dengan event.getSource()
    @FXML
    private void handleAksiAlat(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        if ("btnSimpanAlat".equals(sumber.getId())) {
            simpanAlat();
        } else if ("btnResetAlat".equals(sumber.getId())) {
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

    // KeyEvent: menolak karakter non-angka (event.consume())
    @FXML
    private void handleHanyaAngka(KeyEvent event) {
        String karakter = event.getCharacter();
        if (!karakter.isEmpty() && karakter.charAt(0) >= ' ' && !karakter.matches("\\d")) {
            event.consume();
        }
    }

    private void simpanAlat() {
        try {
            bersihkanErrorAlat();
            boolean valid = true;

            String jenis = jenisTerpilih();
            String kode = tfKode.getText().trim().toUpperCase();
            String nama = tfNama.getText().trim();
            String khusus = tfKhusus.getText().trim();
            LocalDate tanggal = dpPengadaan.getValue();
            String catatan = taCatatan.getText().trim();

            // 1) Presence + Regex + Uniqueness
            if (kode.isEmpty()) {
                setError(tfKode, lblErrKode, "Kode alat wajib diisi.");
                valid = false;
            } else if (!kode.matches("^[A-Z]\\d{3}$")) {
                setError(tfKode, lblErrKode, "Format kode: 1 huruf + 3 angka (contoh: T002).");
                valid = false;
            } else if (rental.cariAlat(kode) != null) {
                setError(tfKode, lblErrKode, "Kode alat sudah digunakan.");
                valid = false;
            }

            // 2) Presence + Length
            if (nama.isEmpty()) {
                setError(tfNama, lblErrNama, "Nama alat wajib diisi.");
                valid = false;
            } else if (nama.length() > 40) {
                setError(tfNama, lblErrNama, "Nama alat maksimal 40 karakter.");
                valid = false;
            }

            // 3) Data type + Range
            valid &= validasiAngka(tfHarga, lblErrHarga, "Harga sewa", 1, 10_000_000, false);
            valid &= validasiAngka(tfStok, lblErrStok, "Stok", 0, 1000, true);

            // Atribut khusus sesuai jenis
            if (jenis.equals("Tenda")) {
                valid &= validasiAngka(tfKhusus, lblErrKhusus, "Kapasitas tenda", 1, 20, true);
            } else if (jenis.equals("Carrier")) {
                valid &= validasiAngka(tfKhusus, lblErrKhusus, "Kapasitas carrier", 1, 150, true);
            } else if (khusus.isEmpty()) {
                setError(tfKhusus, lblErrKhusus, "Kolom ini wajib diisi.");
                valid = false;
            } else if (!khusus.matches("^[A-Za-z ]{2,30}$")) {
                setError(tfKhusus, lblErrKhusus, "Hanya huruf, 2-30 karakter.");
                valid = false;
            }

            // 4) Presence tanggal + Range tanggal
            if (tanggal == null) {
                setError(dpPengadaan, lblErrTanggal, "Tanggal pengadaan wajib dipilih.");
                valid = false;
            } else if (tanggal.isAfter(LocalDate.now())) {
                setError(dpPengadaan, lblErrTanggal, "Tanggal tidak boleh di masa depan.");
                valid = false;
            }

            if (!valid) {
                DialogHelper.warning("Validasi Gagal",
                        "Terdapat isian yang belum valid. Periksa kolom bertanda merah.");
                return;
            }

            if (!DialogHelper.konfirmasi("Konfirmasi Simpan", "Simpan alat baru?",
                    jenis + " " + nama + " (" + kode + ") akan ditambahkan.")) {
                return;
            }

            AlatCamping baru = rental.tambahAlatBaru(jenis, kode, nama,
                    tfHarga.getText().trim(), tfStok.getText().trim(), khusus,
                    tanggal, catatan.isEmpty() ? null : catatan, chkNonaktif.isSelected());

            DialogHelper.info("Berhasil", "Alat " + baru.getNamaAlat() + " berhasil ditambahkan.");
            resetFormAlat();
            refreshAlat();
            refreshComboTransaksi();

        } catch (DataPenyewaanException e) {
            DialogHelper.error("Gagal Menyimpan", e.getMessage());
        } catch (NullPointerException e) {
            DialogHelper.error("Data Tidak Lengkap", "Ada komponen form yang belum terisi.");
            e.printStackTrace();
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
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

    private void aturFieldKhusus(String label, String prompt) {
        lblKhusus.setText(label);
        tfKhusus.setPromptText(prompt);
        tfKhusus.clear();
        hapusError(tfKhusus, lblErrKhusus);
    }

    private String jenisTerpilih() {
        Toggle t = tgJenis.getSelectedToggle();
        return t == null ? "Tenda" : ((RadioButton) t).getText();
    }

    // ---------- Pencarian & daftar alat ----------

    // KeyEvent: live search; Esc mereset pencarian
    @FXML
    private void handleCari(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            tfCari.clear();
            cbFilter.setValue("Semua");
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
        cbFilter.setValue("Semua");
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
            StringBuilder sb = new StringBuilder(alat.getInfoTeks()).append("\n\n");
            if (alat instanceof DapatDisewakan) {
                sb.append("Dapat disewakan : Ya\n");
            }
            if (alat instanceof DapatDiperiksa) {
                sb.append("Dapat diperiksa : Ya -> ")
                  .append(((DapatDiperiksa) alat).getPanduanPeriksaTeks());
            }
            DialogHelper.info("Detail Alat", sb.toString());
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

    // TextInputDialog + Optional
    private void ubahStok(AlatCamping alat) {
        Optional<String> hasil = DialogHelper.inputTeks("Ubah Stok",
                "Alat: " + alat.getNamaAlat(), "Masukkan stok baru:",
                String.valueOf(alat.getStok()));

        hasil.ifPresent(teks -> {
            try {
                int stokBaru = Integer.parseInt(teks.trim());
                rental.ubahStok(alat.getKodeAlat(), stokBaru);
                refreshAlat();
                refreshComboTransaksi();
                DialogHelper.info("Stok Diperbarui",
                        "Stok " + alat.getNamaAlat() + " sekarang " + stokBaru + ".");
            } catch (NumberFormatException e) {
                DialogHelper.error("Input Tidak Valid", "Stok harus berupa bilangan bulat.");
            } catch (DataPenyewaanException e) {
                DialogHelper.error("Gagal Mengubah Stok", e.getMessage());
            }
        });
    }

    @FXML
    private void handleHapusAlat(ActionEvent event) {
        AlatCamping alat = lvAlat.getSelectionModel().getSelectedItem();
        if (alat == null) {
            DialogHelper.warning("Pilih Alat", "Pilih salah satu alat pada daftar terlebih dahulu.");
            return;
        }
        if (DialogHelper.konfirmasi("Konfirmasi Penghapusan", "Hapus data alat?",
                "Apakah Anda yakin ingin menghapus " + alat.getNamaAlat() + "?")) {
            try {
                rental.hapusAlat(alat.getKodeAlat());
                refreshAlat();
                refreshComboTransaksi();
                DialogHelper.info("Terhapus", "Data alat telah dihapus.");
            } catch (DataPenyewaanException e) {
                DialogHelper.error("Gagal Menghapus", e.getMessage());
            }
        }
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
        if ("btnSimpanPelanggan".equals(sumber.getId())) {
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

    private void simpanPelanggan() {
        try {
            bersihkanErrorPelanggan();
            boolean valid = true;

            String id = tfIdPelanggan.getText().trim().toUpperCase();
            String nama = tfNamaPelanggan.getText().trim();
            String email = tfEmail.getText().trim();
            String telp = tfTelepon.getText().trim();

            // Presence + Regex + Uniqueness
            if (id.isEmpty()) {
                setError(tfIdPelanggan, lblErrId, "ID pelanggan wajib diisi.");
                valid = false;
            } else if (!id.matches("^P\\d{3}$")) {
                setError(tfIdPelanggan, lblErrId, "Format ID: huruf P + 3 angka (contoh: P004).");
                valid = false;
            } else if (rental.cariPelanggan(id) != null) {
                setError(tfIdPelanggan, lblErrId, "ID pelanggan sudah terdaftar.");
                valid = false;
            }

            // Presence + Regex nama
            if (nama.isEmpty()) {
                setError(tfNamaPelanggan, lblErrNamaPel, "Nama wajib diisi.");
                valid = false;
            } else if (!nama.matches("^[A-Za-z ]{3,40}$")) {
                setError(tfNamaPelanggan, lblErrNamaPel, "Nama hanya huruf, 3-40 karakter.");
                valid = false;
            }

            // Regex email
            if (!email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
                setError(tfEmail, lblErrEmail, "Format email tidak valid.");
                valid = false;
            }

            // Regex + panjang telepon
            if (telp.isEmpty()) {
                setError(tfTelepon, lblErrTelepon, "No. telepon wajib diisi.");
                valid = false;
            } else if (!telp.matches("^08\\d{8,11}$")) {
                setError(tfTelepon, lblErrTelepon, "Harus diawali 08 dan 10-13 digit.");
                valid = false;
            }

            if (!valid) {
                DialogHelper.warning("Validasi Gagal",
                        "Terdapat isian yang belum valid. Periksa kolom bertanda merah.");
                return;
            }

            Pelanggan baru = rental.tambahPelangganBaru(id, nama, email, telp);
            DialogHelper.info("Berhasil", "Pelanggan " + baru.getNama() + " berhasil ditambahkan.");
            resetFormPelanggan();
            refreshPelanggan();
            refreshComboTransaksi();

        } catch (DataPenyewaanException e) {
            DialogHelper.error("Gagal Menyimpan", e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
        }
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

    @FXML
    private void handleKlikPelanggan(MouseEvent event) {
        Pelanggan p = lvPelanggan.getSelectionModel().getSelectedItem();
        if (p != null && event.getClickCount() == 2) {
            DialogHelper.info("Detail Pelanggan", p.getInfoTeks());
        }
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
        if ("btnProsesSewa".equals(sumber.getId())) {
            prosesSewa();
        } else {
            resetFormTransaksi();
        }
    }

    // ActionEvent ComboBox + KeyEvent: estimasi biaya diperbarui langsung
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
            if (alat == null || hari < 1) {
                lblEstimasi.setText("Estimasi biaya: -");
            } else {
                lblEstimasi.setText("Estimasi biaya: Rp"
                        + String.format("%.0f", alat.getHargaSewa() * hari));
            }
        } catch (NumberFormatException e) {
            lblEstimasi.setText("Estimasi biaya: -");
        }
    }

    private void prosesSewa() {
        try {
            bersihkanErrorTransaksi();
            boolean valid = true;

            Pelanggan pelanggan = cbPelanggan.getValue();
            AlatCamping alat = cbAlat.getValue();
            LocalDate tanggal = dpTanggalSewa.getValue();

            // Presence (ComboBox tidak boleh null)
            if (pelanggan == null) {
                setError(cbPelanggan, lblErrPelanggan, "Pilih pelanggan terlebih dahulu.");
                valid = false;
            }
            if (alat == null) {
                setError(cbAlat, lblErrAlat, "Pilih alat terlebih dahulu.");
                valid = false;
            }

            // Range tanggal
            if (tanggal == null) {
                setError(dpTanggalSewa, lblErrTglSewa, "Tanggal sewa wajib dipilih.");
                valid = false;
            } else if (tanggal.isBefore(LocalDate.now())) {
                setError(dpTanggalSewa, lblErrTglSewa, "Tanggal sewa tidak boleh sebelum hari ini.");
                valid = false;
            }

            // Tipe data + range durasi
            valid &= validasiAngka(tfDurasi, lblErrDurasi, "Durasi", 1, 30, true);

            if (!valid) {
                DialogHelper.warning("Validasi Gagal",
                        "Terdapat isian yang belum valid. Periksa kolom bertanda merah.");
                return;
            }

            int durasi = Integer.parseInt(tfDurasi.getText().trim());

            if (!DialogHelper.konfirmasi("Konfirmasi Transaksi", "Proses penyewaan?",
                    pelanggan.getNama() + " menyewa " + alat.getNamaAlat()
                    + " selama " + durasi + " hari.")) {
                return;
            }

            String hasil = rental.sewaAlat(pelanggan.getIdPelanggan(), alat.getKodeAlat(),
                    tanggal, durasi);
            taHasil.setText(hasil);
            DialogHelper.info("Transaksi Berhasil", "Penyewaan " + alat.getNamaAlat() + " berhasil dicatat.");
            resetFormTransaksi();
            refreshAlat();
            refreshComboTransaksi();

        } catch (DataPenyewaanException e) {
            taHasil.setText("ERROR: " + e.getMessage());
            DialogHelper.error("Transaksi Gagal", e.getMessage());
        } catch (Exception e) {
            DialogHelper.error("Kesalahan Sistem", "Terjadi kesalahan tak terduga. Silakan coba lagi.");
            e.printStackTrace();
        }
    }

    private void resetFormTransaksi() {
        cbPelanggan.setValue(null);
        cbAlat.setValue(null);
        dpTanggalSewa.setValue(LocalDate.now());
        tfDurasi.clear();
        lblEstimasi.setText("Estimasi biaya: -");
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
        taRiwayat.setText(rental.getRiwayatTeks());
        updateStatus("Riwayat dimuat ulang");
    }

    // ChoiceDialog + Optional
    @FXML
    private void handleFilterRiwayat(ActionEvent event) {
        Optional<String> pilihan = DialogHelper.pilih("Filter Riwayat",
                "Saring catatan aktivitas", "Tampilkan yang memuat:",
                Arrays.asList("Semua", "login", "menyewa", "ditambahkan", "dihapus", "logout"),
                "Semua");

        pilihan.ifPresent(kata -> {
            String teks = rental.getRiwayatTeks();
            if (kata.equals("Semua")) {
                taRiwayat.setText(teks);
                return;
            }
            StringBuilder sb = new StringBuilder();
            for (String baris : teks.split("\n")) {
                if (baris.toLowerCase().contains(kata.toLowerCase())) {
                    sb.append(baris).append("\n");
                }
            }
            taRiwayat.setText(sb.length() == 0 ? "Tidak ada catatan yang cocok." : sb.toString());
            updateStatus("Riwayat difilter: " + kata);
        });
    }

    // =====================================================
    //  HELPER VALIDASI & STATUS
    // =====================================================

    // Validasi tipe data + rentang nilai; menampilkan pesan & border merah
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
            setError(field, err, namaField + (bulat ? " harus berupa bilangan bulat."
                    : " harus berupa angka."));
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

