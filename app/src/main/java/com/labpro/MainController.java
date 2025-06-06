package com.labpro;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.controller.KurirController;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Kurir;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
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
    private void loadKurir() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/HalamanKurir.fxml"));
        Parent pane = loader.load();
        KurirController kurirCtrl = loader.getController();

        DataAdapter<List<Kurir>> adapter =new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        KurirRepository kurirRepo = new KurirRepository(adapter);
        List<Kurir> kurirs = kurirRepo.findAll();
        Kurir loggedKurir = null;
        for (Kurir k : kurirs) {
            if (k.getId().equals("K004")) {

                loggedKurir = k;
                break;
            }
        }
        kurirCtrl.setCurrentCourier(loggedKurir); 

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
