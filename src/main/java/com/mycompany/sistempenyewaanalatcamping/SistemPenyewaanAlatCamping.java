/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;

/**
 *
 * @author sefir
 */

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SistemPenyewaanAlatCamping extends Application {

    // ---------- Kredensial petugas (sederhana, untuk keperluan praktikum) ----------
    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";

    // ---------- Style ----------
    private static final String BTN_MENU = "-fx-background-color: #cfd8dc; -fx-text-fill: #263238; -fx-font-weight: bold;";
    private static final String BTN_MENU_HOVER = "-fx-background-color: #81c784; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_AKSI = "-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_AKSI_HOVER = "-fx-background-color: #1b5e20; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_NETRAL = "-fx-background-color: #90a4ae; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_NETRAL_HOVER = "-fx-background-color: #607d8b; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String TEKS_ERROR = "-fx-text-fill: #c62828; -fx-font-weight: bold;";
    private static final String TEKS_OK = "-fx-text-fill: #2e7d32; -fx-font-weight: bold;";

    // ---------- Model ----------
    private RentalAlatCamping rental;

    // ---------- Stage & Scene ----------
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    // ---------- Login ----------
    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label lblErrorLogin;

    // ---------- Dashboard ----------
    private BorderPane dashboardRoot;
    private Label lblPetugas;
    private Label lblStatus;

    // View Daftar Alat
    private Node viewAlat;
    private TextField fieldCari;
    private ComboBox<String> comboFilter;
    private ListView<AlatCamping> listAlat;
    private TextArea areaDetail;

    // View lain
    private Node viewTambah;
    private Node viewTransaksi;
    private Node viewPelanggan;
    private Node viewRiwayat;
    private TextArea areaHasil;
    private TextArea areaPelanggan;
    private TextArea areaRiwayat;

    // =====================================================
    //  START: titik awal GUI (Stage)
    // =====================================================
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        // Integrasi dengan model + File I/O (Deserialization)
        rental = RentalAlatCamping.muatData();
        if (rental == null) {
            rental = buatDataAwal();
        }

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        // Auto-save saat jendela ditutup
        stage.setOnCloseRequest(e -> rental.simpanData());

        tampilkanLogin();
        stage.show();
    }

    private RentalAlatCamping buatDataAwal() {
        RentalAlatCamping r = new RentalAlatCamping();

        r.tambahAlat(new Tenda("T001", "Tenda Dome", 50000, 5, 4));
        r.tambahAlat(new Kompor("K001", "Kompor Portable", 20000, 3, "Gas"));
        r.tambahAlat(new Carrier("C001", "Carrier Gunung", 30000, 4, 60));
        r.tambahAlat(new Matras("M001", "Matras Camping", 10000, 8, "Aluminium"));

        r.tambahPelanggan(new Pelanggan("P001", "Budi"));
        r.tambahPelanggan(new Pelanggan("P002", "Siti"));
        r.tambahPelanggan(new Pelanggan("P003", "Andi"));

        r.catatAktivitas("Sistem rental dibuat dengan data awal.");
        return r;
    }

    // =====================================================
    //  PERPINDAHAN SCENE (1 Stage, 2 Scene)
    // =====================================================
    private void tampilkanLogin() {
        fieldUser.clear();
        fieldPass.clear();
        lblErrorLogin.setText("");

        stage.setTitle("Login Petugas - Rental Alat Camping");
        stage.setScene(sceneLogin);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.sizeToScene();
        stage.setResizable(false);   // Login: ukuran tetap
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        refreshAlat();

        stage.setTitle("Dashboard - Sistem Penyewaan Alat Camping");
        stage.setScene(sceneDashboard);
        stage.setResizable(true);    // Dashboard: boleh di-resize
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setWidth(1000);
        stage.setHeight(650);
        stage.centerOnScreen();
    }

    // =====================================================
    //  SCENE 1: LOGIN
    //  Layout: VBox (root) + GridPane (form) + HBox (tombol)
    // =====================================================
    private Scene buatSceneLogin() {
        Label judul = new Label("RENTAL ALAT CAMPING");
        judul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");
        Label sub = new Label("Silakan login sebagai petugas");

        fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(fieldPass, 1, 1);

        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        aturHover(btnMasuk, BTN_AKSI, BTN_AKSI_HOVER);
        aturHover(btnReset, BTN_NETRAL, BTN_NETRAL_HOVER);

        HBox barisTombol = new HBox(10, btnMasuk, btnReset);
        barisTombol.setAlignment(Pos.CENTER);

        lblErrorLogin = new Label();
        lblErrorLogin.setStyle(TEKS_ERROR);

        Label petunjuk = new Label("Hint: admin / admin123");
        petunjuk.setStyle("-fx-text-fill: #78909c; -fx-font-size: 11px;");

        // ActionEvent: klik tombol, Enter di PasswordField
        btnMasuk.setOnAction(e -> prosesLogin());
        fieldPass.setOnAction(e -> prosesLogin());
        btnReset.setOnAction(e -> {
            fieldUser.clear();
            fieldPass.clear();
            lblErrorLogin.setText("");
            fieldUser.requestFocus();
        });

        VBox root = new VBox(15, judul, sub, form, barisTombol, lblErrorLogin, petunjuk);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 400, 380);
    }

    private void prosesLogin() {
        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();

        if (user.equals(USERNAME) && pass.equals(PASSWORD)) {
            lblPetugas.setText("Petugas: " + user);
            rental.catatAktivitas("Petugas " + user + " login.");
            tampilkanDashboard();
        } else {
            lblErrorLogin.setText("Username atau password salah!");
            fieldPass.clear();
        }
    }

    // =====================================================
    //  SCENE 2: DASHBOARD
    //  Layout: BorderPane (Top/Left/Center/Bottom)
    // =====================================================
    private Scene buatSceneDashboard() {
        dashboardRoot = new BorderPane();

        // Center views harus dibuat dulu sebelum status bar dipakai
        viewAlat = buatViewAlat();
        viewTambah = buatViewTambah();
        viewTransaksi = buatViewTransaksi();
        viewPelanggan = buatViewPelanggan();
        viewRiwayat = buatViewRiwayat();

        dashboardRoot.setTop(buatNavbar());
        dashboardRoot.setLeft(buatSidebar());
        dashboardRoot.setBottom(buatStatusBar());
        dashboardRoot.setCenter(viewAlat);

        return new Scene(dashboardRoot, 1000, 650);
    }

    // ---------- TOP: navbar (HBox) ----------
    private HBox buatNavbar() {
        Label judul = new Label("Sistem Penyewaan Alat Camping");
        judul.setStyle("-fx-text-fill: white; -fx-font-size: 18px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblPetugas = new Label("Petugas: -");
        lblPetugas.setStyle("-fx-text-fill: white;");

        Button btnLogout = new Button("Logout");
        aturHover(btnLogout, BTN_NETRAL, BTN_NETRAL_HOVER);
        btnLogout.setOnAction(e -> {
            rental.simpanData();
            rental.catatAktivitas("Petugas logout.");
            tampilkanLogin();            // kembali ke Scene Login
        });

        HBox navbar = new HBox(15, judul, spacer, lblPetugas, btnLogout);
        navbar.setPadding(new Insets(12));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #2e7d32;");
        return navbar;
    }

    // ---------- LEFT: sidebar (VBox) ----------
    private VBox buatSidebar() {
        Button btnAlat = new Button("Daftar Alat");
        Button btnTambah = new Button("Tambah Alat");
        Button btnTransaksi = new Button("Transaksi Sewa");
        Button btnPelanggan = new Button("Pelanggan");
        Button btnRiwayat = new Button("Riwayat Aktivitas");
        Button btnGudang = new Button("Info Gudang");
        Button btnSimpan = new Button("Simpan Data");

        Button[] semua = {btnAlat, btnTambah, btnTransaksi, btnPelanggan,
            btnRiwayat, btnGudang, btnSimpan};
        for (Button b : semua) {
            b.setMaxWidth(Double.MAX_VALUE);
            aturHover(b, BTN_MENU, BTN_MENU_HOVER);   // MouseEvent hover
        }

        btnAlat.setOnAction(e -> {
            refreshAlat();
            dashboardRoot.setCenter(viewAlat);
        });
        btnTambah.setOnAction(e -> dashboardRoot.setCenter(viewTambah));
        btnTransaksi.setOnAction(e -> dashboardRoot.setCenter(viewTransaksi));
        btnPelanggan.setOnAction(e -> {
            areaPelanggan.setText(rental.getDaftarPelangganTeks());
            dashboardRoot.setCenter(viewPelanggan);
        });
        btnRiwayat.setOnAction(e -> {
            areaRiwayat.setText(rental.getRiwayatTeks());
            dashboardRoot.setCenter(viewRiwayat);
        });
        btnGudang.setOnAction(e -> {
            Alert info = new Alert(Alert.AlertType.INFORMATION);
            info.setTitle("Informasi Gudang");
            info.setHeaderText("Komponen Gudang (Composition)");
            info.setContentText(rental.getInfoGudangTeks());
            info.showAndWait();
        });
        btnSimpan.setOnAction(e -> {
            rental.simpanData();
            updateStatus("Data berhasil disimpan ke data_rental.dat");
        });

        VBox sidebar = new VBox(8, btnAlat, btnTambah, btnTransaksi,
                btnPelanggan, btnRiwayat, btnGudang, btnSimpan);
        sidebar.setPadding(new Insets(12));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: #eceff1;");
        return sidebar;
    }

    // ---------- BOTTOM: status bar (HBox) ----------
    private HBox buatStatusBar() {
        lblStatus = new Label("Siap.");
        HBox bar = new HBox(lblStatus);
        bar.setPadding(new Insets(6, 12, 6, 12));
        bar.setStyle("-fx-background-color: #cfd8dc;");
        return bar;
    }

    private void updateStatus(String pesan) {
        lblStatus.setText(pesan + "  |  Total alat: " + rental.getJumlahAlat()
                + "  |  Total pelanggan: " + rental.getJumlahPelanggan());
    }

    // =====================================================
    //  CENTER VIEW 1: Daftar Alat (live search + double click)
    // =====================================================
    private Node buatViewAlat() {
        fieldCari = new TextField();
        fieldCari.setPromptText("Cari nama / kode alat... (Esc untuk reset)");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);

        comboFilter = new ComboBox<>();
        comboFilter.getItems().addAll("Semua", "Tenda", "Kompor", "Carrier", "Matras");
        comboFilter.setValue("Semua");

        Button btnReset = new Button("Reset");
        aturHover(btnReset, BTN_NETRAL, BTN_NETRAL_HOVER);

        HBox barCari = new HBox(10, new Label("Cari:"), fieldCari,
                new Label("Jenis:"), comboFilter, btnReset);
        barCari.setAlignment(Pos.CENTER_LEFT);

        listAlat = new ListView<>();
        listAlat.setCellFactory(lv -> new ListCell<AlatCamping>() {
            @Override
            protected void updateItem(AlatCamping alat, boolean kosong) {
                super.updateItem(alat, kosong);
                setText(kosong || alat == null ? null : alat.getRingkasan());
            }
        });
        VBox.setVgrow(listAlat, Priority.ALWAYS);

        areaDetail = new TextArea("Klik dua kali (double-click) salah satu alat untuk melihat detail.");
        areaDetail.setEditable(false);
        areaDetail.setPrefRowCount(8);

        // --- KeyEvent: live search saat mengetik ---
        fieldCari.setOnKeyReleased(e -> refreshAlat());
        // --- KeyEvent: shortcut ESC untuk reset pencarian ---
        fieldCari.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                resetPencarian();
            }
        });
        // --- ActionEvent: pilihan ComboBox ---
        comboFilter.setOnAction(e -> refreshAlat());
        btnReset.setOnAction(e -> resetPencarian());
        // --- MouseEvent: double-click pada daftar ---
        listAlat.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                AlatCamping alat = listAlat.getSelectionModel().getSelectedItem();
                if (alat != null) {
                    areaDetail.setText(buatDetailAlat(alat));
                }
            }
        });

        VBox view = new VBox(10, new Label("DAFTAR ALAT CAMPING"), barCari, listAlat, areaDetail);
        ((Label) view.getChildren().get(0)).setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
        view.setPadding(new Insets(15));
        return view;
    }

    private void resetPencarian() {
        fieldCari.clear();
        comboFilter.setValue("Semua");
        refreshAlat();
        updateStatus("Pencarian direset");
    }

    private void refreshAlat() {
        listAlat.getItems().setAll(
                rental.cariAlatFilter(fieldCari.getText(), comboFilter.getValue()));
        updateStatus("Menampilkan " + listAlat.getItems().size() + " alat");
    }

    // Memanfaatkan polymorphism + interface + instanceof (Modul 6-7)
    private String buatDetailAlat(AlatCamping alat) {
        StringBuilder sb = new StringBuilder(alat.getInfoTeks());
        sb.append("\n\n");

        if (alat instanceof DapatDisewakan) {
            sb.append("Dapat disewakan : Ya\n");
        }
        if (alat instanceof DapatDiperiksa) {
            sb.append("Dapat diperiksa : Ya -> ")
              .append(((DapatDiperiksa) alat).getPanduanPeriksaTeks());
        }
        return sb.toString();
    }

    // =====================================================
    //  CENTER VIEW 2: Tambah Alat (GridPane + ComboBox)
    // =====================================================
    private Node buatViewTambah() {
        ComboBox<String> comboJenis = new ComboBox<>();
        comboJenis.getItems().addAll("Tenda", "Kompor", "Carrier", "Matras");
        comboJenis.setValue("Tenda");

        TextField fKode = new TextField();
        TextField fNama = new TextField();
        TextField fHarga = new TextField();
        TextField fStok = new TextField();
        TextField fKhusus = new TextField();
        fKode.setPromptText("contoh: T002");
        fNama.setPromptText("contoh: Tenda Family");
        fHarga.setPromptText("contoh: 75000");
        fStok.setPromptText("contoh: 3");
        fKhusus.setPromptText("Kapasitas tenda (orang)");

        Label lblKhusus = new Label("Kapasitas (orang):");

        // ActionEvent ComboBox: label & prompt berubah sesuai jenis
        comboJenis.setOnAction(e -> {
            switch (comboJenis.getValue()) {
                case "Tenda":
                    lblKhusus.setText("Kapasitas (orang):");
                    fKhusus.setPromptText("Kapasitas tenda (orang)");
                    break;
                case "Kompor":
                    lblKhusus.setText("Jenis bahan bakar:");
                    fKhusus.setPromptText("contoh: Gas");
                    break;
                case "Carrier":
                    lblKhusus.setText("Kapasitas (liter):");
                    fKhusus.setPromptText("contoh: 60");
                    break;
                default:
                    lblKhusus.setText("Jenis matras:");
                    fKhusus.setPromptText("contoh: Aluminium");
            }
            fKhusus.clear();
        });

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Jenis alat:"), 0, 0);
        form.add(comboJenis, 1, 0);
        form.add(new Label("Kode alat:"), 0, 1);
        form.add(fKode, 1, 1);
        form.add(new Label("Nama alat:"), 0, 2);
        form.add(fNama, 1, 2);
        form.add(new Label("Harga sewa (Rp):"), 0, 3);
        form.add(fHarga, 1, 3);
        form.add(new Label("Stok:"), 0, 4);
        form.add(fStok, 1, 4);
        form.add(lblKhusus, 0, 5);
        form.add(fKhusus, 1, 5);

        Button btnSimpan = new Button("Simpan Alat");
        Button btnBersih = new Button("Bersihkan");
        aturHover(btnSimpan, BTN_AKSI, BTN_AKSI_HOVER);
        aturHover(btnBersih, BTN_NETRAL, BTN_NETRAL_HOVER);
        HBox barisTombol = new HBox(10, btnSimpan, btnBersih);

        Label lblPesan = new Label();

        btnSimpan.setOnAction(e -> {
            try {
                AlatCamping baru = rental.tambahAlatBaru(comboJenis.getValue(),
                        fKode.getText(), fNama.getText(), fHarga.getText(),
                        fStok.getText(), fKhusus.getText());
                lblPesan.setStyle(TEKS_OK);
                lblPesan.setText("Berhasil menambahkan: " + baru.getNamaAlat());
                fKode.clear(); fNama.clear(); fHarga.clear();
                fStok.clear(); fKhusus.clear();
                refreshAlat();
                updateStatus("Alat baru ditambahkan");
            } catch (DataPenyewaanException ex) {
                lblPesan.setStyle(TEKS_ERROR);
                lblPesan.setText("ERROR: " + ex.getMessage());
            }
        });
        btnBersih.setOnAction(e -> {
            fKode.clear(); fNama.clear(); fHarga.clear();
            fStok.clear(); fKhusus.clear();
            lblPesan.setText("");
        });

        Label judul = new Label("TAMBAH ALAT CAMPING");
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox view = new VBox(15, judul, form, barisTombol, lblPesan);
        view.setPadding(new Insets(15));
        return view;
    }

    // =====================================================
    //  CENTER VIEW 3: Transaksi Sewa
    // =====================================================
    private Node buatViewTransaksi() {
        TextField fId = new TextField();
        TextField fKode = new TextField();
        fId.setPromptText("contoh: P001");
        fKode.setPromptText("contoh: T001");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("ID Pelanggan:"), 0, 0);
        form.add(fId, 1, 0);
        form.add(new Label("Kode Alat:"), 0, 1);
        form.add(fKode, 1, 1);

        Button btnProses = new Button("Proses Sewa");
        aturHover(btnProses, BTN_AKSI, BTN_AKSI_HOVER);

        areaHasil = new TextArea();
        areaHasil.setEditable(false);
        areaHasil.setPromptText("Hasil transaksi akan tampil di sini...");
        VBox.setVgrow(areaHasil, Priority.ALWAYS);

        Runnable proses = () -> {
            try {
                String hasil = rental.sewaAlat(fId.getText(), fKode.getText());
                areaHasil.setText(hasil);
                refreshAlat();
                updateStatus("Transaksi berhasil");
            } catch (DataPenyewaanException ex) {
                areaHasil.setText("ERROR: " + ex.getMessage());
                updateStatus("Transaksi gagal");
            }
        };
        btnProses.setOnAction(e -> proses.run());
        fKode.setOnAction(e -> proses.run());   // Enter di TextField

        Label judul = new Label("TRANSAKSI PENYEWAAN");
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox view = new VBox(15, judul, form, btnProses, areaHasil);
        view.setPadding(new Insets(15));
        return view;
    }

    // =====================================================
    //  CENTER VIEW 4: Pelanggan (HashMap)
    // =====================================================
    private Node buatViewPelanggan() {
        TextField fId = new TextField();
        TextField fNama = new TextField();
        fId.setPromptText("contoh: P004");
        fNama.setPromptText("Nama pelanggan");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("ID Pelanggan:"), 0, 0);
        form.add(fId, 1, 0);
        form.add(new Label("Nama:"), 0, 1);
        form.add(fNama, 1, 1);

        Button btnTambah = new Button("Tambah");
        Button btnCari = new Button("Cari by ID");
        Button btnSemua = new Button("Tampilkan Semua");
        aturHover(btnTambah, BTN_AKSI, BTN_AKSI_HOVER);
        aturHover(btnCari, BTN_NETRAL, BTN_NETRAL_HOVER);
        aturHover(btnSemua, BTN_NETRAL, BTN_NETRAL_HOVER);

        areaPelanggan = new TextArea();
        areaPelanggan.setEditable(false);
        VBox.setVgrow(areaPelanggan, Priority.ALWAYS);

        btnTambah.setOnAction(e -> {
            try {
                Pelanggan p = rental.tambahPelangganBaru(fId.getText(), fNama.getText());
                areaPelanggan.setText("Pelanggan berhasil ditambahkan.\n\n" + p.getInfoTeks());
                fId.clear();
                fNama.clear();
                updateStatus("Pelanggan baru ditambahkan");
            } catch (DataPenyewaanException ex) {
                areaPelanggan.setText("ERROR: " + ex.getMessage());
            }
        });
        btnCari.setOnAction(e -> {
            try {
                String id = RentalAlatCamping.validasiTeks(fId.getText(), "ID pelanggan");
                Pelanggan p = rental.cariPelanggan(id);
                if (p == null) {
                    throw new DataPenyewaanException(
                            "Pelanggan dengan ID " + id + " tidak ditemukan.");
                }
                areaPelanggan.setText("Data ditemukan.\n\n" + p.getInfoTeks());
            } catch (DataPenyewaanException ex) {
                areaPelanggan.setText("ERROR: " + ex.getMessage());
            }
        });
        btnSemua.setOnAction(e -> areaPelanggan.setText(rental.getDaftarPelangganTeks()));

        HBox barisTombol = new HBox(10, btnTambah, btnCari, btnSemua);

        Label judul = new Label("DATA PELANGGAN");
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox view = new VBox(15, judul, form, barisTombol, areaPelanggan);
        view.setPadding(new Insets(15));
        return view;
    }

    // =====================================================
    //  CENTER VIEW 5: Riwayat Aktivitas (File TXT)
    // =====================================================
    private Node buatViewRiwayat() {
        areaRiwayat = new TextArea();
        areaRiwayat.setEditable(false);
        VBox.setVgrow(areaRiwayat, Priority.ALWAYS);

        Button btnMuat = new Button("Muat Ulang");
        aturHover(btnMuat, BTN_AKSI, BTN_AKSI_HOVER);
        btnMuat.setOnAction(e -> areaRiwayat.setText(rental.getRiwayatTeks()));

        Label judul = new Label("RIWAYAT AKTIVITAS RENTAL");
        judul.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        VBox view = new VBox(10, judul, btnMuat, areaRiwayat);
        view.setPadding(new Insets(15));
        return view;
    }

    // =====================================================
    //  HELPER: efek hover (MouseEvent)
    // =====================================================
    private void aturHover(Button tombol, String normal, String hover) {
        tombol.setStyle(normal);
        tombol.setOnMouseEntered(e -> tombol.setStyle(hover));
        tombol.setOnMouseExited(e -> tombol.setStyle(normal));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
