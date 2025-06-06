package com.labpro;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;

public class MainController{
    @FXML private AnchorPane contentPane;
    @FXML private Button userButton;

    @FXML
    public void loadDashboard() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/Dashboard.fxml"));
        contentPane.getChildren().removeIf(node -> node != userButton); // hapus semua kecuali userButton
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userButton.toFront(); // pastikan tombol tetap di atas

    }

    @FXML
    private void loadTransaksi() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/Transaksi.fxml"));
        contentPane.getChildren().setAll(pane);
    }

    @FXML
    private void loadKurir() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/Kurir.fxml"));
        contentPane.getChildren().setAll(pane);
    }

    @FXML
    private void loadManajemenKurir() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/ManajemenKurir.fxml"));
        contentPane.getChildren().removeIf(node -> node != userButton);
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userButton.toFront();
    }



    @FXML
    private void loadLaporan() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/ManajemenParsel.fxml"));
        contentPane.getChildren().removeIf(node -> node != userButton); // hapus semua kecuali userButton
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userButton.toFront(); // pastikan tombol tetap di atas
    }

    @FXML
    private void loadManajemenPengiriman() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/ManajemenPengiriman.fxml"));
        contentPane.getChildren().removeIf(node -> node != userButton); // hapus semua kecuali userButton
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userButton.toFront(); // pastikan tombol tetap di atas
    }

    @FXML
    private void loadSetting() throws Exception{
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/Kurir.fxml"));
        contentPane.getChildren().setAll(pane);
    }
}
