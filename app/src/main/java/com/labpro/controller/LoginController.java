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
import com.labpro.model.Kurir;
import com.labpro.utils.SceneManager;
import com.labpro.exception.LoginException;
import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.fasterxml.jackson.core.type.TypeReference;

import java.time.LocalDateTime;
import java.util.List;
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
    private KurirRepository kurirRepo;

    public LoginController() {
        // Initialize kurir repository untuk tracking login
        DataAdapter<List<Kurir>> kurirAdapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        kurirRepo = new KurirRepository(kurirAdapter);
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

    public void handleLogin() { 
        System.out.println("Attempting login...");
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        if (username.isEmpty()) {
            new Alert(AlertType.WARNING, "Username tidak boleh kosong!").showAndWait();
            return;
        }

        try {
            Akun target = new Akun(); 
            target = target.validateLogin(username, password);
            this.currentAccountID = target.getId();
            System.out.println(this.currentAccountID);

            navigateToDashboard(target);

        }
        catch (LoginException e) {
            new Alert(AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    /**
     * Update waktu login terakhir kurir untuk sistem notifikasi
     */
    private void updateKurirLoginTime(String kurirId) {
        try {
            List<Kurir> allKurir = kurirRepo.findAll();
            
            for (Kurir kurir : allKurir) {
                if (kurir.getNama().equals(kurirId)) { 
                    LocalDateTime loginTime = LocalDateTime.now();
                    kurir.setLastLoginTime(loginTime);
                    kurirRepo.update(kurir);
                    
                    System.out.println("Login time updated untuk kurir: " + kurir.getNama() + 
                                     " pada: " + loginTime);
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error updating kurir login time: " + e.getMessage());
        }
    }

    public void navigateToDashboard(Akun user) {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        SceneManager sceneManager = new SceneManager(stage);
        if (user.isAdmin()) {
            sceneManager.showAdminDashboard(user);   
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