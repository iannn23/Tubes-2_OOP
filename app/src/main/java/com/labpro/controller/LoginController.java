package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.control.PasswordField;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.labpro.model.Akun;
import com.labpro.model.Kurir;
import com.labpro.exception.LoginException;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.MainController;
import com.labpro.controller.KurirController;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class LoginController {

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Button btnLogin;
    private String currentAccountID;

    private Stage primaryStage; // simpan stage untuk diganti

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage; // fungsi yang dipanggil oleh App.start saat memulai app
    }

    public void changeScene(String fxmlFile, String title) {
        try {
            // Load FXML loader untuk memuat file fxml baru
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            // Scene baru dari root FXML yang sudah di-load
            Scene newScene = new Scene(root);

            // set ke primaryStage
            primaryStage.setScene(newScene);
            primaryStage.setTitle(title);
            primaryStage.centerOnScreen();

        }  catch (Exception e) {
            // Tangani error jika file FXML gagal dimuat
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Gagal memuat halaman " + title).showAndWait();
        }
    }

    public void handleLogin() { // handle login
        // lakukan validasi format dahulu
        System.out.println("Attempting login...");
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.isEmpty()) {
            new Alert(AlertType.WARNING, "Username tidak boleh kosong!").showAndWait();
            return;
        }

        try {
            Akun target = new Akun(); // construct akun untuk menyimpan info akun apabila ditemukan
            target = target.validateLogin(username, password);
            this.currentAccountID = target.getId();
            System.out.println(this.currentAccountID);

            navigateToDashboard(target);

        }
        catch (LoginException e) {
            new Alert(AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    public void navigateToDashboard(Akun user) {
        if (user.isAdmin()) {
            
            loadAdminDashboard(user);
        }
        else {
            System.out.println(user.getId());
            loadCourierDashboard(user);
            System.out.println("Login Berhasil!");
        }
    }

    private void loadAdminDashboard(Akun user) {
        try {
            // membuat loader
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main.fxml"));
            Parent root = loader.load();

            // Logika pembuatan mainController
            MainController mainController = loader.getController();
            mainController.setCurrentUser(user);
            mainController.loadDashboard();
            primaryStage.setOnCloseRequest(event -> {
                System.out.println("Application closing - Cleaning up threads...");
                mainController.stopDigitalClock();
            });

            // membuat scene baru
            Scene newScene = new Scene(root);
            primaryStage.setTitle("Admin Dashboard - O.W.C.A");
            primaryStage.setScene(newScene);
            primaryStage.centerOnScreen();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Gagal memuat halaman Admin.").showAndWait();
        }
    }

    private void loadCourierDashboard(Akun user) {
        // Untuk sementara, kita arahkan ke main.fxml juga tapi dengan judul berbeda.
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/HalamanKurir.fxml"));
            Parent root = loader.load();
            KurirController kurirCtrl = loader.getController();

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
            kurirCtrl.setCurrentCourier(loggedKurir); 


            Scene newScene = new Scene(root);
            primaryStage.setTitle("Halaman Kurir - O.W.C.A");
            primaryStage.setScene(newScene);
            primaryStage.centerOnScreen();
            
            System.out.println("Kurir page loaded successfully");

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(AlertType.ERROR, "Gagal memuat halaman Kurir.").showAndWait();
        }
    }
}
