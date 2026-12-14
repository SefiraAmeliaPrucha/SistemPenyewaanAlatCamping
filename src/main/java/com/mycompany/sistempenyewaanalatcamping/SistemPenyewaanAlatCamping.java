/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping;

/**
 *
 * @author sefir
 */

import com.mycompany.sistempenyewaanalatcamping.controller.DashboardController;
import com.mycompany.sistempenyewaanalatcamping.controller.LoginController;
import com.mycompany.sistempenyewaanalatcamping.model.RentalAlatCamping;
import com.mycompany.sistempenyewaanalatcamping.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Bootstrapper aplikasi (MVC wiring): menyiapkan Model, memuat View (FXML)
 * dengan FXMLLoader non-statis, lalu menyuntikkan Model ke Controller
 * (Dependency Injection). Kelas ini tidak berisi logika bisnis maupun
 * penyusunan komponen UI.
 */
public class SistemPenyewaanAlatCamping extends Application {

    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String JUDUL_LOGIN = "Login Petugas - Rental Alat Camping";
    private static final String JUDUL_DASHBOARD = "Dashboard - Sistem Penyewaan Alat Camping";
    private static final double LEBAR_DASHBOARD = 1100;
    private static final double TINGGI_DASHBOARD = 700;
    private static final double MIN_LEBAR_DASHBOARD = 1000;
    private static final double MIN_TINGGI_DASHBOARD = 650;

    private RentalAlatCamping rental;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.rental = new RentalAlatCamping();
        muatModel();

        // WindowEvent: konfirmasi sebelum jendela ditutup
        primaryStage.setOnCloseRequest(event -> {
            boolean keluar = DialogHelper.konfirmasi("Keluar Aplikasi", "Tutup aplikasi?",
                    "Data akan disimpan otomatis sebelum aplikasi ditutup.");
            if (!keluar || !simpanSebelumKeluar()) {
                event.consume();   // batalkan penutupan jendela
            }
        });

        if (tampilkanLogin()) {
            primaryStage.show();
        }
    }

    /** Memuat data dari berkas; jika belum ada / gagal, memakai data contoh. */
    private void muatModel() {
        try {
            if (!rental.muatDataDariFile()) {
                rental.isiDataContoh();
            }
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.warning("Peringatan Muat Data",
                    "Data lama tidak dapat dimuat (" + e.getMessage() + ").\n"
                    + "Aplikasi memakai data contoh.");
            try {
                rental = new RentalAlatCamping();
                rental.isiDataContoh();
            } catch (IOException ex) {
                DialogHelper.error("Gagal Menyiapkan Data", ex.getMessage());
            }
        }
    }

    /** @return true jika data tersimpan atau pengguna memilih tetap keluar tanpa menyimpan */
    private boolean simpanSebelumKeluar() {
        try {
            rental.simpanDataKeFile();
            return true;
        } catch (IOException e) {
            return DialogHelper.konfirmasi("Gagal Menyimpan",
                    "Data gagal disimpan: " + e.getMessage(),
                    "Tetap keluar tanpa menyimpan?");
        }
    }

    // ---------- Scene 1: Login ----------
    private boolean tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root);
            sceneLogin.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle(JUDUL_LOGIN);
            primaryStage.setScene(sceneLogin);
            primaryStage.setMinWidth(0);
            primaryStage.setMinHeight(0);
            primaryStage.sizeToScene();
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
            return true;
        } catch (IOException | RuntimeException e) {
            tampilkanErrorMuatView("LoginView.fxml", e);
            return false;
        }
    }

    // ---------- Scene 2: Dashboard ----------
    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            // Dependency Injection: Model disuntikkan ke Controller
            DashboardController controller = loader.getController();
            controller.initData(rental, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, LEBAR_DASHBOARD, TINGGI_DASHBOARD);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::simpanData);

            primaryStage.setTitle(JUDUL_DASHBOARD);
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(MIN_LEBAR_DASHBOARD);
            primaryStage.setMinHeight(MIN_TINGGI_DASHBOARD);
            primaryStage.setWidth(LEBAR_DASHBOARD);
            primaryStage.setHeight(TINGGI_DASHBOARD);
            primaryStage.centerOnScreen();
        } catch (IOException | RuntimeException e) {
            tampilkanErrorMuatView("DashboardView.fxml", e);
        }
    }

    private void tampilkanErrorMuatView(String namaBerkas, Exception e) {
        DialogHelper.error("Gagal Memuat Tampilan",
                "Berkas " + namaBerkas + " tidak dapat dimuat:\n" + e.getMessage()
                + "\n\nPastikan berkas berada di src/main/resources/fxml/.");
        if (primaryStage.getScene() == null) {
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
