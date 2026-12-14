/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.controller;

/**
 *
 * @author sefir
 */

import com.mycompany.sistempenyewaanalatcamping.view.DialogHelper;
import java.util.function.Consumer;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller untuk LoginView.fxml: memvalidasi input login, membatasi
 * percobaan gagal, lalu memberi tahu aplikasi utama saat login berhasil.
 */
public class LoginController {

    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "admin123";
    private static final int PANJANG_MINIMAL_PASSWORD = 6;
    private static final int MAKS_PERCOBAAN = 3;
    private static final String ID_BTN_RESET = "btnReset";

    private static final String STYLE_ERROR = "-fx-border-color: red; -fx-border-width: 1.5;";
    private static final String STYLE_BTN_NORMAL =
            "-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold;";
    private static final String STYLE_BTN_HOVER =
            "-fx-background-color: #1b5e20; -fx-text-fill: white; -fx-font-weight: bold;";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblErrorUser;
    @FXML private Label lblErrorPass;
    @FXML private Button btnLogin;

    private Consumer<String> onLoginSuccess;
    private int percobaanGagal = 0;

    @FXML
    public void initialize() {
        // MouseEvent: efek hover pada tombol Masuk
        btnLogin.setStyle(STYLE_BTN_NORMAL);
        btnLogin.setOnMouseEntered(event -> btnLogin.setStyle(STYLE_BTN_HOVER));
        btnLogin.setOnMouseExited(event -> btnLogin.setStyle(STYLE_BTN_NORMAL));
    }

    /** Mendaftarkan aksi yang dijalankan saat login berhasil (menerima nama petugas). */
    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        bersihkanError();
        if (!validasiForm()) {
            DialogHelper.warning("Validasi Gagal", "Lengkapi username dan password dengan benar.");
            return;
        }

        String user = tfUsername.getText().trim();
        if (user.equals(USERNAME_PETUGAS) && pfPassword.getText().equals(PASSWORD_PETUGAS)) {
            percobaanGagal = 0;
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            tanganiLoginGagal();
        }
    }

    // ActionEvent: Reset dipicu tombol; event.getSource() dipakai untuk logging
    @FXML
    private void handleReset(ActionEvent event) {
        Node sumber = (Node) event.getSource();
        if (ID_BTN_RESET.equals(sumber.getId())) {
            bersihkanForm();
        }
    }

    /** Dipanggil aplikasi utama saat tombol ESC ditekan pada Scene login. */
    public void handleShortcutReset() {
        bersihkanForm();
    }

    private boolean validasiForm() {
        boolean valid = true;
        if (tfUsername.getText().trim().isEmpty()) {
            tandaiError(tfUsername, lblErrorUser, "Username wajib diisi.");
            valid = false;
        }
        String password = pfPassword.getText();
        if (password.isEmpty()) {
            tandaiError(pfPassword, lblErrorPass, "Password wajib diisi.");
            valid = false;
        } else if (password.length() < PANJANG_MINIMAL_PASSWORD) {
            tandaiError(pfPassword, lblErrorPass,
                    "Password minimal " + PANJANG_MINIMAL_PASSWORD + " karakter.");
            valid = false;
        }
        return valid;
    }

    private void tanganiLoginGagal() {
        percobaanGagal++;
        pfPassword.clear();
        if (percobaanGagal >= MAKS_PERCOBAAN) {
            percobaanGagal = 0;
            DialogHelper.error("Akses Ditolak",
                    "Login gagal " + MAKS_PERCOBAAN + " kali berturut-turut. Periksa kembali data Anda.");
        } else {
            DialogHelper.error("Login Gagal", "Username atau password salah. Sisa percobaan: "
                    + (MAKS_PERCOBAAN - percobaanGagal));
        }
    }

    private void tandaiError(Control kontrol, Label label, String pesan) {
        kontrol.setStyle(STYLE_ERROR);
        label.setText(pesan);
    }

    private void bersihkanError() {
        tfUsername.setStyle("");
        pfPassword.setStyle("");
        lblErrorUser.setText("");
        lblErrorPass.setText("");
    }

    private void bersihkanForm() {
        tfUsername.clear();
        pfPassword.clear();
        bersihkanError();
        tfUsername.requestFocus();
    }
}
