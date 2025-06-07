package com.labpro;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.controller.KurirController;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Akun;
import com.labpro.model.Kurir;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;


public class MainController implements Initializable {

    @FXML private AnchorPane contentPane;
    @FXML private MenuButton userDropDown;

    // Komponen digital clock untuk interface utama
    @FXML private Label digitalClockLabel;
    @FXML private Label digitalDateLabel;

    // Komponen digital clock untuk dashboard
    @FXML private Label dashboardClockLabel;
    @FXML private Label dashboardDateLabel;

    // Threading untuk digital clock
    private Thread digitalClockThread;
    private volatile boolean isClockRunning = true;
    @FXML private Button userButton;

    // Formatters untuk tampilan jam dan tanggal pada digital clock
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID"));

    // Controllers untuk setiap halaman
    private Object dashboardController;
    private ManajemenParselController manajemenParselController;
    private SettingsController settingsController;

    // Menyimpan informasi akun
    private Akun akunPengguna;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        if (digitalClockLabel != null) {
            digitalClockLabel.setText("BINDING TEST OK");
        }

        if (digitalDateLabel != null) {
            digitalDateLabel.setText("DATE BINDING TEST OK");
        }

        // Start Digital Clock Thread
        new Thread(() -> {
            try {
                Thread.sleep(2000); 
                startDigitalClockThread();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }).start();
    }

    @FXML
    public void loadDashboard() throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
        AnchorPane pane = loader.load();
        contentPane.getChildren().removeIf(node -> node != userDropDown);
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userDropDown.toFront();

        dashboardController = loader.getController();

        try {
            dashboardClockLabel = (Label) pane.lookup("#dashboardClockLabel");
            dashboardDateLabel = (Label) pane.lookup("#dashboardDateLabel");
        } catch (Exception e) {
            dashboardClockLabel = null;
            dashboardDateLabel = null;
        }

        settingsController = null;
        
        System.out.println("Dashboard loaded successfully");
    }

    @FXML
    private void loadTransaksi() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/Transaksi.fxml"));
        contentPane.getChildren().removeIf(node -> node != userDropDown);
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userDropDown.toFront();

        dashboardClockLabel = null;
        dashboardDateLabel = null;
        settingsController = null;
        
        System.out.println("Transaksi page loaded successfully");
    }

    @FXML

    public void loadKurir() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/HalamanKurir.fxml"));
        Parent pane = loader.load();
        KurirController kurirCtrl = loader.getController();

        DataAdapter<List<Kurir>> adapter =new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        KurirRepository kurirRepo = new KurirRepository(adapter);
        List<Kurir> kurirs = kurirRepo.findAll();
        Kurir loggedKurir = null;
        for (Kurir k : kurirs) {
            if (k.getId().equals(akunPengguna.getId())) {

                loggedKurir = k;
                break;
            }
        }
        kurirCtrl.setCurrentCourier(loggedKurir); 


        contentPane.getChildren().removeIf(node -> node != userDropDown);
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userDropDown.toFront();
        dashboardClockLabel = null;
        dashboardDateLabel = null;
        settingsController = null;
        
        System.out.println("Kurir page loaded successfully");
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
        // Load halaman Manajemen Parsel yang sudah dibuat
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ManajemenParsel.fxml"));
        AnchorPane pane = loader.load();
        contentPane.getChildren().removeIf(node -> node != userDropDown);
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userDropDown.toFront();

        // Simpan reference ke controller untuk keperluan refresh data
        manajemenParselController = loader.getController();

        // Reset clock labels dan settings controller
        dashboardClockLabel = null;
        dashboardDateLabel = null;
        settingsController = null;

        System.out.println("Manajemen Parsel page loaded successfully");
    }

    @FXML
    private void loadManajemenPengiriman() throws Exception {
        AnchorPane pane = FXMLLoader.load(getClass().getResource("/fxml/ManajemenPengiriman.fxml"));
        contentPane.getChildren().removeIf(node -> node != userDropDown); // hapus semua kecuali userDropDown
        AnchorPane.setTopAnchor(pane, 0.0);
        AnchorPane.setBottomAnchor(pane, 0.0);
        AnchorPane.setLeftAnchor(pane, 0.0);
        AnchorPane.setRightAnchor(pane, 0.0);
        contentPane.getChildren().add(pane);
        userDropDown.toFront(); // pastikan tombol tetap di atas
    }

    @FXML
    private void loadSetting() throws Exception {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Settings.fxml"));
            AnchorPane pane = loader.load();
            contentPane.getChildren().removeIf(node -> node != userDropDown);
            AnchorPane.setTopAnchor(pane, 0.0);
            AnchorPane.setBottomAnchor(pane, 0.0);
            AnchorPane.setLeftAnchor(pane, 0.0);
            AnchorPane.setRightAnchor(pane, 0.0);
            contentPane.getChildren().add(pane);
            userDropDown.toFront();

            // Simpan reference ke settings controller
            settingsController = loader.getController();

            dashboardClockLabel = null;
            dashboardDateLabel = null;
            
            try {
                dashboardClockLabel = (Label) pane.lookup("#dashboardClockLabel");
                dashboardDateLabel = (Label) pane.lookup("#dashboardDateLabel");
            } catch (Exception e) {
                dashboardClockLabel = null;
                dashboardDateLabel = null;
            }
            
            System.out.println("Settings page loaded successfully");
            System.out.println("Settings controller initialized: " + (settingsController != null));
            
        } catch (Exception e) {
            System.err.println("Error loading Settings page: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void startDigitalClockThread() {
        digitalClockThread = new Thread(() -> {
            while (isClockRunning && !Thread.currentThread().isInterrupted()) {
                try {
                    // Gunakan waktu saat ini
                    LocalDateTime currentTime = LocalDateTime.now();

                    // Format jam dan tanggal
                    String timeText = currentTime.format(timeFormatter);
                    String dateText = currentTime.format(dateFormatter);

                    Platform.runLater(() -> {
                        updateDigitalClock(timeText, dateText);
                    });

                    Thread.sleep(1000);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (Exception e) {
                }
            }
        });

        digitalClockThread.setDaemon(true);
        digitalClockThread.setName("DigitalClockThread-OWCA");
        digitalClockThread.setPriority(Thread.NORM_PRIORITY);
        digitalClockThread.start();
        
        System.out.println("Digital clock thread started: " + digitalClockThread.getName());
    }

    private void updateDigitalClock(String timeText, String dateText) {
        try {
            if (digitalClockLabel != null) {
                digitalClockLabel.textProperty().setValue(timeText);
                Platform.runLater(() -> digitalClockLabel.setText(timeText));
            }

            if (digitalDateLabel != null) {
                digitalDateLabel.textProperty().setValue(dateText);
                Platform.runLater(() -> digitalDateLabel.setText(dateText));
            }

            if (dashboardClockLabel != null) {
                dashboardClockLabel.textProperty().setValue(timeText);
                Platform.runLater(() -> dashboardClockLabel.setText(timeText));
            }

            if (dashboardDateLabel != null) {
                dashboardDateLabel.textProperty().setValue(dateText);
                Platform.runLater(() -> dashboardDateLabel.setText(dateText));
            }

        } catch (Exception e) {
        }
    }

    /**
     * Stop digital clock thread saat aplikasi ditutup
     */
    public void stopDigitalClock() {
        System.out.println("Stopping digital clock threads...");
        
        // Stop main digital clock thread
        isClockRunning = false;
        if (digitalClockThread != null && digitalClockThread.isAlive()) {
            digitalClockThread.interrupt();
            try {
                digitalClockThread.join(2000);
                System.out.println("Main digital clock thread stopped");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Error stopping main digital clock thread");
            }
        }
    }

    /**
     * Get waktu saat ini dari thread
     */
    public String getCurrentTime() {
        return LocalDateTime.now().format(timeFormatter);
    }

    /**
     * Get tanggal saat ini dari thread
     */
    public String getCurrentDate() {
        return LocalDateTime.now().format(dateFormatter);
    }

    /**
     * Cek apakah digital clock thread masih running
     */
    public boolean isDigitalClockRunning() {
        return isClockRunning && digitalClockThread != null && digitalClockThread.isAlive();
    }


    public String getThreadInfo() {
        if (digitalClockThread != null) {
            return String.format("Thread: %s, State: %s, Alive: %s",
                    digitalClockThread.getName(),
                    digitalClockThread.getState(),
                    digitalClockThread.isAlive());
        }
        return "Thread not initialized";
    }

    /**
     * Method untuk refresh data parsel dari controller lain
     */
    public void refreshParselData() {
        if (manajemenParselController != null) {
            manajemenParselController.refreshData();
        }
    }


    public ManajemenParselController getManajemenParselController() {
        return manajemenParselController;
    }

    public SettingsController getSettingsController() {
        return settingsController;
    }

    public Object getDashboardController() {
        return dashboardController;
    }

    public String getControllersStatus() {
        return String.format("Dashboard: %s, ManajemenParsel: %s, Settings: %s",
                dashboardController != null ? "Active" : "Null",
                manajemenParselController != null ? "Active" : "Null",
                settingsController != null ? "Active" : "Null");
    }

    public void cleanupControllers() {
        try {
            dashboardController = null;
            manajemenParselController = null;
            settingsController = null;
            dashboardClockLabel = null;
            dashboardDateLabel = null;
            
            System.out.println("All controller references cleaned up");
        } catch (Exception e) {
            System.err.println("Error during controller cleanup: " + e.getMessage());
        }
    }

    public void setCurrentUser(Akun pengguna) {
        akunPengguna = pengguna;
    }

    @FXML
    public void logoutHandler() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Keluar dari Akun");
        confirm.setHeaderText("Apakah Anda yakin ingin keluar dari akun anda?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) dashboardClockLabel.getScene().getWindow();
            com.labpro.utils.SceneManager sceneManager = new com.labpro.utils.SceneManager(stage);
            sceneManager.showLoginPage();
        }
    }
}

