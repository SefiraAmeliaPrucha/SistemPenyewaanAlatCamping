/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;

/**
 *
 * @author sefir
 */
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Modul 14: Java Programmatic (Stage, WindowEvent, Scene Login + validasi)
 * dipadukan dengan FXML (Scene Dashboard: DashboardView.fxml + DashboardController).
 */
public class SistemPenyewaanAlatCamping extends Application {

    private static final String USERNAME = "admin";
    private static final String PASSWORD = "admin123";
    private static final int MAKS_PERCOBAAN = 3;

    private static final String BTN_AKSI = "-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_AKSI_HOVER = "-fx-background-color: #1b5e20; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_NETRAL = "-fx-background-color: #90a4ae; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String BTN_NETRAL_HOVER = "-fx-background-color: #607d8b; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";
    private static final String LABEL_ERROR = "-fx-text-fill: red; -fx-font-size: 11px;";

    private RentalAlatCamping rental;
    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private DashboardController dashboardController;

    private TextField fieldUser;
    private PasswordField fieldPass;
    private Label lblErrorUser;
    private Label lblErrorPass;
    private int percobaanGagal = 0;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;

        rental = RentalAlatCamping.muatData();
        if (rental == null) {
            rental = buatDataAwal();
        }

        // ERROR HANDLING: pemuatan FXML dibungkus try-catch
        try {
            sceneLogin = buatSceneLogin();
            sceneDashboard = muatSceneDashboard();
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            DialogHelper.error("Gagal Memuat Tampilan",
                    "Antarmuka tidak dapat dimuat:\n" + e.getMessage());
            Platform.exit();
            return;
        }

        // WINDOW EVENT: konfirmasi sebelum jendela ditutup
        stage.setOnCloseRequest(event -> {
            boolean ya = DialogHelper.konfirmasi("Keluar Aplikasi",
                    "Tutup aplikasi?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup.");
            if (ya) {
                rental.simpanData();
            } else {
                event.consume();   // batalkan penutupan jendela
            }
        });

        tampilkanLogin();
        stage.show();
    }

    private RentalAlatCamping buatDataAwal() {
        RentalAlatCamping r = new RentalAlatCamping();

        r.tambahAlat(new Tenda("T001", "Tenda Dome", 50000, 5, 4));
        r.tambahAlat(new Kompor("K001", "Kompor Portable", 20000, 3, "Gas"));
        r.tambahAlat(new Carrier("C001", "Carrier Gunung", 30000, 4, 60));
        r.tambahAlat(new Matras("M001", "Matras Camping", 10000, 8, "Aluminium"));

        r.tambahPelanggan(new Pelanggan("P001", "Budi", "budi@mail.com", "081234567890"));
        r.tambahPelanggan(new Pelanggan("P002", "Siti", "siti@mail.com", "081298765432"));
        r.tambahPelanggan(new Pelanggan("P003", "Andi", "andi@mail.com", "085212345678"));

        r.catatAktivitas("Sistem rental dibuat dengan data awal.");
        return r;
    }

    // ---------- Memuat FXML + menghubungkan ke Controller ----------
    private Scene muatSceneDashboard() throws IOException {
        URL lokasi = getClass().getResource("DashboardView.fxml");
        if (lokasi == null) {
            throw new IOException("File DashboardView.fxml tidak ditemukan. Letakkan di "
                    + "src/main/resources/com/mycompany/sistempenyewaanalatcamping/");
        }

        FXMLLoader loader = new FXMLLoader(lokasi);
        Parent root = loader.load();

        dashboardController = loader.getController();
        dashboardController.inisialisasi(rental, this::tampilkanLogin);

        return new Scene(root, 1100, 700);
    }

    // ---------- Perpindahan Scene ----------
    private void tampilkanLogin() {
        fieldUser.clear();
        fieldPass.clear();
        bersihkanErrorLogin();

        stage.setTitle("Login Petugas - Rental Alat Camping");
        stage.setScene(sceneLogin);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.sizeToScene();
        stage.setResizable(false);
        stage.centerOnScreen();
    }

    private void tampilkanDashboard(String petugas) {
        dashboardController.setPetugas(petugas);
        dashboardController.refreshSemua();

        stage.setTitle("Dashboard - Sistem Penyewaan Alat Camping");
        stage.setScene(sceneDashboard);
        stage.setResizable(true);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.setWidth(1100);
        stage.setHeight(700);
        stage.centerOnScreen();
    }

    // ---------- SCENE LOGIN (Java programmatic) ----------
    private Scene buatSceneLogin() {
        Label judul = new Label("RENTAL ALAT CAMPING");
        judul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #2e7d32;");
        Label sub = new Label("Silakan login sebagai petugas");

        fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        fieldPass = new PasswordField();
        fieldPass.setPromptText("Password (min. 6 karakter)");

        lblErrorUser = new Label();
        lblErrorUser.setStyle(LABEL_ERROR);
        lblErrorPass = new Label();
        lblErrorPass.setStyle(LABEL_ERROR);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(4);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(lblErrorUser, 1, 1);
        form.add(new Label("Password:"), 0, 2);
        form.add(fieldPass, 1, 2);
        form.add(lblErrorPass, 1, 3);

        Button btnMasuk = new Button("Masuk");
        Button btnReset = new Button("Reset");
        aturHover(btnMasuk, BTN_AKSI, BTN_AKSI_HOVER);
        aturHover(btnReset, BTN_NETRAL, BTN_NETRAL_HOVER);

        HBox barisTombol = new HBox(10, btnMasuk, btnReset);
        barisTombol.setAlignment(Pos.CENTER);

        Label petunjuk = new Label("Hint: admin / admin123");
        petunjuk.setStyle("-fx-text-fill: #78909c; -fx-font-size: 11px;");

        // ActionEvent + parameter getSource()
        btnMasuk.setOnAction(event -> prosesLogin());
        fieldPass.setOnAction(event -> prosesLogin());
        btnReset.setOnAction(event -> {
            Button sumber = (Button) event.getSource();
            fieldUser.clear();
            fieldPass.clear();
            bersihkanErrorLogin();
            fieldUser.requestFocus();
            System.out.println("Form login direset oleh tombol: " + sumber.getText());
        });

        VBox root = new VBox(15, judul, sub, form, barisTombol, petunjuk);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);

        return new Scene(root, 420, 380);
    }

    // ---------- VALIDASI LOGIN ----------
    private void prosesLogin() {
        bersihkanErrorLogin();

        String user = fieldUser.getText().trim();
        String pass = fieldPass.getText();
        boolean valid = true;

        // Validasi keberadaan + panjang
        if (user.isEmpty()) {
            tandaiError(fieldUser, lblErrorUser, "Username wajib diisi.");
            valid = false;
        }
        if (pass.isEmpty()) {
            tandaiError(fieldPass, lblErrorPass, "Password wajib diisi.");
            valid = false;
        } else if (pass.length() < 6) {
            tandaiError(fieldPass, lblErrorPass, "Password minimal 6 karakter.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.warning("Validasi Gagal",
                    "Lengkapi username dan password dengan benar.");
            return;
        }

        if (user.equals(USERNAME) && pass.equals(PASSWORD)) {
            percobaanGagal = 0;
            rental.catatAktivitas("Petugas " + user + " login.");
            tampilkanDashboard(user);
        } else {
            percobaanGagal++;
            fieldPass.clear();
            if (percobaanGagal >= MAKS_PERCOBAAN) {
                percobaanGagal = 0;
                DialogHelper.error("Akses Ditolak",
                        "Login gagal " + MAKS_PERCOBAAN + " kali berturut-turut. Coba lagi dengan data yang benar.");
            } else {
                DialogHelper.error("Login Gagal",
                        "Username atau password salah. Sisa percobaan: "
                        + (MAKS_PERCOBAAN - percobaanGagal));
            }
        }
    }

    private void tandaiError(Control kontrol, Label label, String pesan) {
        kontrol.setStyle(STYLE_ERROR);
        label.setText(pesan);
    }

    private void bersihkanErrorLogin() {
        fieldUser.setStyle("");
        fieldPass.setStyle("");
        lblErrorUser.setText("");
        lblErrorPass.setText("");
    }

    private void aturHover(Button tombol, String normal, String hover) {
        tombol.setStyle(normal);
        tombol.setOnMouseEntered(e -> tombol.setStyle(hover));
        tombol.setOnMouseExited(e -> tombol.setStyle(normal));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
