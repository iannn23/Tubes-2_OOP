package com.labpro.utils; // atau package utility Anda


import com.labpro.controller.KurirController;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.MainController; // Asumsi controller admin Anda adalah MainController
import com.labpro.model.Akun;
import com.labpro.model.Kurir;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.io.IOException;
import java.util.List;

public class SceneManager {

    private Stage primaryStage;

    public SceneManager(Stage primaryStage) {
        this.primaryStage = primaryStage;
    }

    // Metode untuk pindah ke halaman login (tidak perlu data)
    public void showLoginPage() {
        changeScene("/fxml/Login.fxml", "Login OWCA", null);
    }

    // Metode untuk pindah ke dashboard admin (perlu data Akun admin)
    public void showAdminDashboard(Akun adminUser) {
        changeScene("/fxml/main.fxml", "Admin Dashboard", adminUser);
    }

    // Metode untuk pindah ke dashboard kurir (perlu data Akun kurir)
    public void showCourierDashboard(Akun courierUser) {
        changeScene("/fxml/HalamanKurir.fxml", "Kurir Dashboard", courierUser);
    }

    // Metode utama yang serbaguna (sekarang private)
    private void changeScene(String fxmlFile, String title, Akun user) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            if (user != null) {
                if (loader.getController() instanceof MainController) {
                    try {
                        MainController controller = loader.getController();
                    controller.setCurrentUser(user);
                    controller.loadDashboard();
                    primaryStage.setOnCloseRequest(event -> {
                        System.out.println("Application closing - Cleaning up threads...");
                        controller.stopDigitalClock();
                    });
                } catch (Exception e) {
                    System.err.println("Gagal memuat FXML: " + fxmlFile);
                    e.printStackTrace();
                }
                } else if (loader.getController() instanceof KurirController) {
                    KurirController controller = loader.getController();
                    DataAdapter<List<Kurir>> adapter =new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
                    KurirRepository kurirRepo = new KurirRepository(adapter);
                    List<Kurir> kurirs = kurirRepo.findAll();
                    Kurir loggedKurir = null;
                    for (Kurir k : kurirs) {
                        if (k.getId().equals(user.getId())) {

                            loggedKurir = k;
                            break;
                        }
                    }
                    controller.setCurrentCourier(loggedKurir); 
                }
            }

            Scene newScene = new Scene(root);
            primaryStage.setScene(newScene);
            primaryStage.setTitle(title);
            primaryStage.centerOnScreen();

        } catch (IOException e) {
            System.err.println("Gagal memuat FXML: " + fxmlFile);
            e.printStackTrace();
        }
    }
}