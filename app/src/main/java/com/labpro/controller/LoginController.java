package com.labpro.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import com.labpro.model.Akun;
import com.labpro.utils.SceneManager;
import com.labpro.exception.LoginException;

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
        Stage stage = (Stage) usernameField.getScene().getWindow();
        SceneManager sceneManager = new SceneManager(stage);
        if (user.isAdmin()) {
            sceneManager.showAdminDashboard(user);   
            // loadAdminDashboard(user);
        }
        else {
            System.out.println(user.getId());
            sceneManager.showCourierDashboard(user);
            System.out.println("Login Berhasil!");
        }
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }
}
