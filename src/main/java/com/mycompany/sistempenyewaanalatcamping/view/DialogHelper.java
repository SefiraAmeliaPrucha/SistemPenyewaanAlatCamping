/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.sistempenyewaanalatcamping.view;

/**
 *
 * @author sefir
 */

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/**
 * Modul 14: utilitas reusable untuk seluruh variasi Alert dan Dialog.
 * Dipakai bersama oleh kode Java murni (login) dan Controller FXML.
 */
public class DialogHelper {

    private static void tampilkan(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void info(String judul, String pesan) {
        tampilkan(AlertType.INFORMATION, judul, pesan);
    }

    public static void warning(String judul, String pesan) {
        tampilkan(AlertType.WARNING, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampilkan(AlertType.ERROR, judul, pesan);
    }

    // CONFIRMATION: true jika pengguna menekan OK (Optional aman dari null)
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);

        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    // TextInputDialog: meminta satu masukan teks cepat
    public static Optional<String> inputTeks(String judul, String header,
            String label, String nilaiAwal) {
        TextInputDialog dialog = new TextInputDialog(nilaiAwal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

    // ChoiceDialog<T>: meminta pilihan dari daftar
    public static <T> Optional<T> pilih(String judul, String header,
            String label, List<T> pilihan, T nilaiAwal) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(nilaiAwal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}
