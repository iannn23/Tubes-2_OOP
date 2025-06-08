package com.labpro;
import java.io.IOException;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.*;
import java.util.Locale;
import java.util.ResourceBundle;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.controller.KurirController;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Akun;
import com.labpro.model.Kurir;
import com.labpro.plugin.Plugin;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.ProgressIndicator;

import java.net.URL;
import java.net.URLClassLoader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Optional;
import java.util.ResourceBundle;
import com.labpro.model.Akun;
import com.labpro.utils.PluginManager;
import javafx.scene.control.Button;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;


public class MainController implements Initializable {

    @FXML private AnchorPane contentPane;
    @FXML private MenuButton userDropDown;
    @FXML private Button btnPlugin;

    // Komponen digital clock untuk interface utama
    @FXML private Label digitalClockLabel;
    @FXML private Label digitalDateLabel;

    // Komponen digital clock untuk dashboard
    @FXML private Label dashboardClockLabel;
    @FXML private Label dashboardDateLabel;

    // Komponen loading
    @FXML private ProgressIndicator loadingIndicator;
    
    //user button
    @FXML private Button userButton;

    private final String TARGET_PLUGIN_NAME = "Analytics";

    // Threading untuk digital clock
    private Thread digitalClockThread;
    private volatile boolean isClockRunning = true;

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
        showLoading();
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Dashboard.fxml"));
                AnchorPane pane = loader.load();

                dashboardController = loader.getController();
                settingsController = null;

                try {
                    dashboardClockLabel = (Label) pane.lookup("#dashboardClockLabel");
                    dashboardDateLabel = (Label) pane.lookup("#dashboardDateLabel");
                } catch (Exception e) {
                    dashboardClockLabel = null;
                    dashboardDateLabel = null;
                }

                Platform.runLater(() -> {
                    setContentWithFade(pane);
                    hideLoading();
                });

            } catch (Exception e) {
                Platform.runLater(this::hideLoading);
                e.printStackTrace();
            }
        }).start();
        
    }

    @FXML
    public void loadKurir() throws IOException {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/HalamanKurir.fxml"));
        Parent pane = loader.load();
        KurirController kurirCtrl = loader.getController();

        DataAdapter<List<Kurir>> adapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        KurirRepository kurirRepo = new KurirRepository(adapter);
        List<Kurir> kurirs = kurirRepo.findAll();
        Kurir loggedKurir = null;
        
        for (Kurir k : kurirs) {
            if (k.getId().equals(akunPengguna.getId())) {
                loggedKurir = k;
                // REMOVED: Login time update di sini - biarkan KurirController yang handle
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
    private void loadManajemenParsel() throws Exception {
        showLoading();
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ManajemenParsel.fxml"));
                AnchorPane pane = loader.load();

                // Simpan reference ke controller untuk keperluan refresh data
                manajemenParselController = loader.getController();

                // Reset clock labels dan settings controller
                dashboardClockLabel = null;
                dashboardDateLabel = null;
                settingsController = null;

                Platform.runLater(() -> {
                    setContentWithFade(pane);
                    hideLoading();
                });

            } catch (Exception e) {
                Platform.runLater(this::hideLoading);
                e.printStackTrace();
            }
        }).start();
    }


    @FXML
    private void loadManajemenPengiriman() throws Exception {
        showLoading();
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/ManajemenPengiriman.fxml"));
                AnchorPane pane = loader.load();

                Platform.runLater(() -> {
                    setContentWithFade(pane);
                    hideLoading();
                });

            } catch (Exception e) {
                Platform.runLater(this::hideLoading);
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void loadSetting() throws Exception {
        showLoading();
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/Settings.fxml"));
                AnchorPane pane = loader.load();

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

                Platform.runLater(() -> {
                    setContentWithFade(pane);
                    hideLoading();
                });

            } catch (Exception e) {
                Platform.runLater(this::hideLoading);
                e.printStackTrace();
            }
        }).start();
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
            Stage stage = (Stage) userDropDown.getScene().getWindow();
            com.labpro.utils.SceneManager sceneManager = new com.labpro.utils.SceneManager(stage);
            sceneManager.showLoginPage();
        }
    }

    private void showLoading() {
        if (loadingIndicator != null) loadingIndicator.setVisible(true);
    }

    private void hideLoading() {
        if (loadingIndicator != null) loadingIndicator.setVisible(false);
    }

    private void setContentWithFade(Node newContent) {
        AnchorPane.setTopAnchor(newContent, 0.0);
        AnchorPane.setBottomAnchor(newContent, 0.0);
        AnchorPane.setLeftAnchor(newContent, 0.0);
        AnchorPane.setRightAnchor(newContent, 0.0);

        contentPane.getChildren().removeIf(node -> node != userDropDown);
        contentPane.getChildren().add(newContent);
        userDropDown.toFront();

        FadeTransition fadeIn = new FadeTransition(Duration.millis(400), newContent);
        fadeIn.setFromValue(0.0);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    // Helper method for alerts
    private void showErrorAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showInformationAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    // Implementasi metode loadPluginPage
    @FXML
    private void loadPluginPage() {
        showLoading();
        new Thread(() -> {
            try {
                // Mendapatkan instance PluginManager
                PluginManager pluginManager = PluginManager.getInstance();

                // Mendapatkan daftar plugin yang dimuat
                List<Plugin> loadedPlugins = pluginManager.getLoadedPlugins(); // Pastikan ada method ini di PluginManager

                if (loadedPlugins.isEmpty()) {
                    Platform.runLater(() -> {
                        hideLoading();
                        showInformationAlert("Informasi Plugin", "Tidak ada plugin yang aktif dimuat.");
                    });
                    return;
                }

               // ubah nanti untuk memilih multiple plugin
                Plugin pluginToLoad = loadedPlugins.get(0);
                System.out.println("DEBUG (Main): Attempting to load UI for plugin: " + pluginToLoad.getName());

                Optional<URLClassLoader> pluginClassLoaderOptional = pluginManager.getPluginClassLoader(pluginToLoad.getName());
                if (pluginClassLoaderOptional.isEmpty()) {
                    System.err.println("ERROR (Main): ClassLoader for plugin '" + pluginToLoad.getName() + "' not found in PluginManager.");
                    Platform.runLater(() -> {
                        hideLoading();
                        showErrorAlert("Error", "ClassLoader untuk plugin '" + pluginToLoad.getName() + "' tidak ditemukan.");
                    });
                    return;
                }
                URLClassLoader pluginClassLoader = pluginClassLoaderOptional.get();
                System.out.println("DEBUG (Main): Retrieved plugin ClassLoader: " + pluginClassLoader.getClass().getName());
                System.out.println("DEBUG (Main): Plugin ClassLoader URLs: " + Arrays.toString(pluginClassLoader.getURLs()));

                Optional<Node> viewNodeOptional = pluginToLoad.getView(pluginClassLoader);

                if (viewNodeOptional.isPresent()) {
                    final Parent pluginView = (Parent) viewNodeOptional.get();
                    System.out.println("DEBUG (Main): Plugin view obtained from plugin.");

                    Platform.runLater(() -> {
                        setContentWithFade(pluginView);
                        hideLoading();
                        showInformationAlert("Plugin Dimuat", "Tampilan plugin '" + pluginToLoad.getName() + "' berhasil dimuat!");
                        dashboardController = null;
                        manajemenParselController = null;
                        settingsController = null;
                    });
                } else {
                    System.err.println("ERROR (Main): Plugin " + pluginToLoad.getName() + " does not provide any view or widget.");
                    Platform.runLater(() -> {
                        hideLoading();
                        showInformationAlert("Informasi Plugin", "Plugin '" + pluginToLoad.getName() + "' tidak menyediakan tampilan FXML atau widget.");
                    });
                }

            } catch (Exception e) {
                System.err.println("FATAL ERROR (Main) during loadPluginPage: " + e.getMessage());
                Platform.runLater(this::hideLoading);
                e.printStackTrace();
                showErrorAlert("Error Memuat Plugin", "Gagal memuat halaman plugin: " + e.getMessage());
            }
        }).start();
    }
}

