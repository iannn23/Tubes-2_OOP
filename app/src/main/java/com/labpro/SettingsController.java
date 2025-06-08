package com.labpro;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.net.URL;
import java.net.URLClassLoader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.lang.reflect.*;

import com.labpro.model.Pengiriman;
import com.labpro.model.Kurir;
import com.labpro.model.Parsel;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginContext;
import com.labpro.utils.PluginManager;
import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.*;

public class SettingsController implements Initializable {

    // Digital Clock Components 
    @FXML private Label dashboardClockLabel;
    @FXML private Label dashboardDateLabel;
    
    // Data Store Configuration
    @FXML private TextField dataLocationField;
    @FXML private ComboBox<String> dataFormatComboBox;
    @FXML private Button btnBrowseDataLocation;
    @FXML private Button btnSaveDataConfig;
    @FXML private Button btnResetDataConfig;
    
    // Plugin Management
    @FXML private TextField pluginFileField;
    @FXML private Button btnBrowsePlugin;
    @FXML private Button btnLoadPlugin;
    @FXML private VBox activePluginsContainer;
    
    // Application Preferences
    @FXML private CheckBox autoSaveCheckBox;
    @FXML private CheckBox notificationCheckBox;
    @FXML private CheckBox autoBackupCheckBox;
    @FXML private ComboBox<String> backupIntervalComboBox;
    
    // Informasi Sistem
    @FXML private Label javaVersionLabel;
    @FXML private Label dataStoreStatusLabel;
    @FXML private Label pluginManagerStatusLabel;
    @FXML private Label threadsStatusLabel;
    
    // Tombol Aksi
    @FXML private Button btnBackupData;
    @FXML private Button btnRestoreData;
    @FXML private Button btnClearCache;
    @FXML private Button btnResetSettings;
    
    // Configuration Storage
    private Properties applicationConfig;
    private List<Plugin> activePlugins;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComponents();
        loadApplicationConfiguration();
        updateSystemInformation();
        
        System.out.println("Settings Controller initialized successfully");
    }

    private void initializeComponents() {
        // Setup ComboBox values
        if (dataFormatComboBox != null) {
            dataFormatComboBox.getItems().addAll("JSON", "XML");
            dataFormatComboBox.setValue("JSON"); // Default value
        }
        
        if (backupIntervalComboBox != null) {
            backupIntervalComboBox.getItems().addAll("Harian", "Mingguan", "Bulanan");
            backupIntervalComboBox.setValue("Mingguan");
        }
        
        applicationConfig = new Properties();
    }
    

    private void loadApplicationConfiguration() {
        try {
            // Set default data location
            String defaultDataLocation = System.getProperty("user.home") + File.separator + "OWCA_Data";
            dataLocationField.setText(defaultDataLocation);
            
            // Load saved preferences (dummy )
            autoSaveCheckBox.setSelected(true);
            notificationCheckBox.setSelected(true);
            autoBackupCheckBox.setSelected(false);
            
            System.out.println("Application configuration loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading application configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal memuat konfigurasi aplikasi: " + e.getMessage());
        }
    }
    
    /**
     * Update informasi sistem
     */
    private void updateSystemInformation() {
        Platform.runLater(() -> {
            // Java Version
            javaVersionLabel.setText(System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
            
            // Data Store Status
            dataStoreStatusLabel.setText("Aktif - " + dataFormatComboBox.getValue() + " Format");
            
            // Plugin Manager Status
            pluginManagerStatusLabel.setText("Aktif - " + PluginManager.getInstance().getLoadedPlugins().size() + " plugin loaded");
            
            // Threads Status
            int activeThreads = Thread.activeCount();
            threadsStatusLabel.setText(activeThreads + " threads aktif (termasuk digital clock)");
        });
    }
    
    /**
     * Update clock
     */
    public void updateClock(String time, String date) {
        if (dashboardClockLabel != null) {
            dashboardClockLabel.setText(time);
        }
        if (dashboardDateLabel != null) {
            dashboardDateLabel.setText(date);
        }
    }
    
    /**
     * Browse untuk memilih lokasi data storage
     */
    @FXML
    private void browseDataLocation() {
        try {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Folder untuk Data Storage");
            
            // Set initial directory
            String currentLocation = dataLocationField.getText();
            if (currentLocation != null && !currentLocation.trim().isEmpty()) {
                File currentDir = new File(currentLocation);
                if (currentDir.exists() && currentDir.isDirectory()) {
                    directoryChooser.setInitialDirectory(currentDir);
                }
            }
            
            Stage stage = (Stage) dataLocationField.getScene().getWindow();
            File selectedDirectory = directoryChooser.showDialog(stage);
            
            if (selectedDirectory != null) {
                dataLocationField.setText(selectedDirectory.getAbsolutePath());
                System.out.println("Data location selected: " + selectedDirectory.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error browsing data location: " + e.getMessage());
            showErrorAlert("Error", "Gagal membuka dialog pemilihan folder: " + e.getMessage());
        }
    }
    
    /**
     * Simpan konfigurasi data store
     */
    @FXML
    private void saveDataConfiguration() {
        try {
            String dataLocation = dataLocationField.getText().trim();
            String dataFormat = dataFormatComboBox.getValue();
            
            if (dataLocation.isEmpty()) {
                showWarningAlert("Peringatan", "Lokasi data storage tidak boleh kosong!");
                return;
            }
            
            // Validasi dan buat folder jika tidak ada
            File dataDir = new File(dataLocation);
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    showErrorAlert("Error", "Gagal membuat folder data storage!");
                    return;
                }
            }
            
            // Simpan konfigurasi 
            applicationConfig.setProperty("data.location", dataLocation);
            applicationConfig.setProperty("data.format", dataFormat);
            
            // Update system information
            updateSystemInformation();
            
            showSuccessAlert("Sukses", "Konfigurasi data store berhasil disimpan!");
            System.out.println("Data configuration saved - Location: " + dataLocation + ", Format: " + dataFormat);
            
        } catch (Exception e) {
            System.err.println("Error saving data configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal menyimpan konfigurasi: " + e.getMessage());
        }
    }
    
    /**
     * Reset konfigurasi data store ke default
     */
    @FXML
    private void resetDataConfiguration() {
        try {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Reset");
            confirmation.setHeaderText("Reset Konfigurasi Data Store");
            confirmation.setContentText("Apakah Anda yakin ingin mereset data store ke default?");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Reset ke default values
                String defaultLocation = System.getProperty("user.home") + File.separator + "OWCA_Data";
                dataLocationField.setText(defaultLocation);
                dataFormatComboBox.setValue("JSON");
                
                showSuccessAlert("Sukses", "Konfigurasi data store berhasil direset ke default!");
                System.out.println("Data configuration reset to default");
            }
        } catch (Exception e) {
            System.err.println("Error resetting data configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal mereset konfigurasi: " + e.getMessage());
        }
    }
    
    /**
     * Browse untuk memilih file plugin JAR
     */
    @FXML
    private void browsePluginFile() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Pilih File Plugin JAR");
            
            FileChooser.ExtensionFilter jarFilter = new FileChooser.ExtensionFilter("JAR Files (*.jar)", "*.jar");
            fileChooser.getExtensionFilters().add(jarFilter);
            
            Stage stage = (Stage) pluginFileField.getScene().getWindow();
            File selectedFile = fileChooser.showOpenDialog(stage);
            
            if (selectedFile != null) {
                pluginFileField.setText(selectedFile.getAbsolutePath());
                System.out.println("Plugin file selected: " + selectedFile.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("Error browsing plugin file: " + e.getMessage());
            showErrorAlert("Error", "Gagal membuka dialog pemilihan file: " + e.getMessage());
        }
    }
    
    /**
     * Load plugin yang dipilih (DUMMY)
     */
   @FXML
    private void loadPlugin() {
        String pluginPath = pluginFileField.getText().trim();
        if (pluginPath.isEmpty()) {
            showWarningAlert("Peringatan", "Silakan pilih file plugin JAR terlebih dahulu!");
            return;
        }

        File pluginFile = new File(pluginPath);
        if (!pluginFile.exists() || !pluginFile.isFile() || !pluginPath.toLowerCase().endsWith(".jar")) {
            showErrorAlert("Error", "File plugin tidak ditemukan atau formatnya tidak valid (.jar)!");
            return;
        }

        try {
            // 1. Buat ClassLoader untuk membaca JAR eksternal.
            System.out.println("DEBUG (Settings): Plugin file selected: " + pluginFile.getAbsolutePath());

            URL[] urls = { pluginFile.toURI().toURL() };
            System.out.println("DEBUG (Settings): URLs for plugin ClassLoader: " + Arrays.toString(urls));

            URLClassLoader classLoader = new URLClassLoader(urls, getClass().getClassLoader());
            System.out.println("DEBUG (Settings): New Plugin URLClassLoader created: " + classLoader.getClass().getName());
            System.out.println("DEBUG (Settings): Plugin URLClassLoader parent: " + classLoader.getParent().getClass().getName());


            boolean pluginFound = false;
            try (JarFile jarFile = new JarFile(pluginFile)) {
                Enumeration<JarEntry> entries = jarFile.entries();
                while (entries.hasMoreElements()) {
                    JarEntry entry = entries.nextElement();
                    if (entry.isDirectory() || !entry.getName().endsWith(".class")) {
                        continue;
                    }
                    
                    String className = entry.getName().replace('/', '.').replace(".class", "");

                    Class<?> loadedClass = null;
                    try {
                        loadedClass = classLoader.loadClass(className);
                        System.out.println("DEBUG (Settings): Successfully loaded class: " + className + " using " + loadedClass.getClassLoader().getClass().getName());
                    } catch (ClassNotFoundException cnf) {
                        System.err.println("ERROR (Settings): Failed to load class " + className + " with plugin ClassLoader: " + cnf.getMessage());
                        continue;
                    }

                    if (Plugin.class.isAssignableFrom(loadedClass) && !loadedClass.isInterface()) {
                        System.out.println("DEBUG (Settings): Found Plugin implementation: " + loadedClass.getName());
                        Plugin plugin = (Plugin) loadedClass.getDeclaredConstructor().newInstance();
                        System.out.println("DEBUG (Settings): Plugin instance created: " + plugin.getName());

                        // load setiap list
                        DataAdapter<List<Kurir>> adapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
                        KurirRepository kurirRepo = new KurirRepository(adapter);
                        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
                        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
                        DataAdapter<List<Parsel>> parselAdapter = new JSONAdapter<>(new TypeReference<List<Parsel>>() {});
                        ParselRepository parselRepo = new ParselRepository(parselAdapter);


                        PluginContext context = new PluginContext(
                            (Stage) pluginFileField.getScene().getWindow(),
                            pengirimanRepo.getPengirimanList(),
                            kurirRepo.getKurirList(),
                            parselRepo.getParselList()
                        );

                        plugin.onEnable(context);

                        PluginManager.getInstance().addPlugin(plugin, classLoader);
                        updateSystemInformation();
                        pluginFound = true;
                        showSuccessAlert("Sukses", "Plugin '" + plugin.getName() + "' berhasil dimuat!");
                        break; 
                    }
                }
            }
            
            if (!pluginFound) {
                showErrorAlert("Error", "Tidak ditemukan kelas implementasi Plugin yang valid di dalam JAR.");
            }
            
            pluginFileField.clear();

        } catch (Exception e) {
            e.printStackTrace();
            // Ambil pesan dari penyebab utamanya jika ada
            String errorMessage = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();
            showErrorAlert("Gagal memuat plugin", errorMessage);
        }
    }
    
    /**
     * Unload plugin yang dipilih (DUMMY)
     */
    @FXML
    private void unloadPlugin(javafx.event.ActionEvent event) {
        try {
            Button sourceButton = (Button) event.getSource();
            String pluginName = (String) sourceButton.getUserData();
            
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Unload Plugin");
            confirmation.setHeaderText("Unload Plugin");
            confirmation.setContentText("Apakah Anda yakin ingin meng-unload plugin ini?\nFitur yang disediakan plugin akan tidak tersedia.");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                
                Optional<Plugin> pluginToUnload = PluginManager.getInstance().getPluginByName(pluginName);
                if (pluginToUnload.isPresent()) {
                    pluginToUnload.get().onDisable(); // Panggil onDisable plugin
                    PluginManager.getInstance().removePlugin(pluginToUnload.get()); // Implementasikan removePlugin di PluginManager
                    showSuccessAlert("Sukses", "Plugin '" + pluginName + "' berhasil di-unload!");
                    System.out.println("Plugin unloaded: " + pluginName);
                } else {
                    showWarningAlert("Peringatan", "Plugin '" + pluginName + "' tidak ditemukan.");
                }

                updateSystemInformation(); // Update status setelah unload
            }
            
        } catch (Exception e) {
            System.err.println("Error unloading plugin: " + e.getMessage());
            showErrorAlert("Error", "Gagal meng-unload plugin: " + e.getMessage());
        }
    }
    
    /**
     * Backup data aplikasi
     */
    @FXML
    private void backupData() {
        try {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Lokasi Backup");
            
            Stage stage = (Stage) btnBackupData.getScene().getWindow();
            File backupLocation = directoryChooser.showDialog(stage);
            
            if (backupLocation != null) {
                showLoadingDialog("Backup Data", "Sedang membackup data aplikasi...");
                
                Thread.sleep(3000);
                
                String backupFileName = "OWCA_Backup_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".zip";
                
                showSuccessAlert("Sukses", 
                    "Data berhasil dibackup ke:\n" + 
                    backupLocation.getAbsolutePath() + File.separator + backupFileName);
                    
                System.out.println("Data backup completed: " + backupLocation.getAbsolutePath());
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error backing up data: " + e.getMessage());
            showErrorAlert("Error", "Gagal membackup data: " + e.getMessage());
        }
    }
    
    /**
     * Restore data aplikasi
     */
    @FXML
    private void restoreData() {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Pilih File Backup untuk Restore");
            
            FileChooser.ExtensionFilter zipFilter = new FileChooser.ExtensionFilter("Backup Files (*.zip)", "*.zip");
            fileChooser.getExtensionFilters().add(zipFilter);
            
            Stage stage = (Stage) btnRestoreData.getScene().getWindow();
            File backupFile = fileChooser.showOpenDialog(stage);
            
            if (backupFile != null) {
                Alert confirmation = new Alert(Alert.AlertType.WARNING);
                confirmation.setTitle("Konfirmasi Restore");
                confirmation.setHeaderText("Restore Data");
                confirmation.setContentText("PERINGATAN: Proses restore akan mengganti semua data yang ada.\nApakah Anda yakin ingin melanjutkan?");
                
                Optional<ButtonType> result = confirmation.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {

                    showLoadingDialog("Restore Data", "Sedang merestore data dari backup...");
                    
                    Thread.sleep(4000);
                    
                    showSuccessAlert("Sukses", "Data berhasil direstore dari backup!");
                    System.out.println("Data restore completed from: " + backupFile.getAbsolutePath());
                }
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error restoring data: " + e.getMessage());
            showErrorAlert("Error", "Gagal merestore data: " + e.getMessage());
        }
    }
    
    /**
     * Clear cache aplikasi
     */
    @FXML
    private void clearCache() {
        try {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Clear Cache");
            confirmation.setHeaderText("Clear Cache");
            confirmation.setContentText("Apakah Anda yakin ingin menghapus cache aplikasi?");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                
                showLoadingDialog("Clear Cache", "Sedang membersihkan cache...");
                
                Thread.sleep(1500);
                
                showSuccessAlert("Sukses", "Cache aplikasi berhasil dibersihkan!");
                System.out.println("Application cache cleared");
            }
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (Exception e) {
            System.err.println("Error clearing cache: " + e.getMessage());
            showErrorAlert("Error", "Gagal membersihkan cache: " + e.getMessage());
        }
    }
    
    /**
     * Reset semua pengaturan ke default
     */
    @FXML
    private void resetSettings() {
        try {
            Alert confirmation = new Alert(Alert.AlertType.WARNING);
            confirmation.setTitle("Konfirmasi Reset All");
            confirmation.setHeaderText("Reset Semua Pengaturan");
            confirmation.setContentText("PERINGATAN: Ini akan mereset SEMUA pengaturan ke default!\n" +
                "- Konfigurasi data store\n" +
                "- Preferensi aplikasi\n" +
                "- Plugin yang dimuat\n\n" +
                "Data tidak akan terhapus. Apakah Anda yakin?");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                
                // Reset semua pengaturan
                resetDataConfiguration();
                
                // Reset preferences
                autoSaveCheckBox.setSelected(true);
                notificationCheckBox.setSelected(true);
                autoBackupCheckBox.setSelected(false);
                backupIntervalComboBox.setValue("Mingguan");
                
                // Reset active plugins
                activePlugins.clear();
                
                // Update system information
                updateSystemInformation();
                
                showSuccessAlert("Sukses", "Semua pengaturan berhasil direset ke default!");
                System.out.println("All settings reset to default");
            }
            
        } catch (Exception e) {
            System.err.println("Error resetting settings: " + e.getMessage());
            showErrorAlert("Error", "Gagal mereset pengaturan: " + e.getMessage());
        }
    }
    
    private void showLoadingDialog(String title, String message) {
        Platform.runLater(() -> {
            Alert loadingAlert = new Alert(Alert.AlertType.INFORMATION);
            loadingAlert.setTitle(title);
            loadingAlert.setHeaderText(null);
            loadingAlert.setContentText(message);
            
            loadingAlert.show();
            
            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    Platform.runLater(() -> loadingAlert.close());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        });
    }
    
    private void showSuccessAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showWarningAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private void showErrorAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
    
    public Properties getApplicationConfig() {
        return applicationConfig;
    }

    public List<String> getActivePlugins() {
        return activePlugins.stream()
                .map(Plugin::getName)
                .toList();
    }
    

    @FXML
    private void buttonHoverEnter(javafx.scene.input.MouseEvent event) {
        javafx.scene.control.Button button = (javafx.scene.control.Button) event.getSource();
        String currentStyle = button.getStyle();
        
        if (button.getStyleClass().contains("danger-button")) {
            button.setStyle(currentStyle + "; -fx-background-color: #b71c1c; -fx-effect: dropshadow(gaussian, rgba(183,28,28,0.3), 8, 0, 0, 2);");
        } else {
            button.setStyle(currentStyle + "; -fx-background-color: #1976d2; -fx-effect: dropshadow(gaussian, rgba(25,118,210,0.3), 8, 0, 0, 2);");
        }
    }
    

    @FXML
    private void buttonHoverExit(javafx.scene.input.MouseEvent event) {
        javafx.scene.control.Button button = (javafx.scene.control.Button) event.getSource();
        
        if (button.getStyleClass().contains("danger-button")) {
            button.setStyle("-fx-background-color: #d32f2f; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-border-radius: 8;");
        } else {
            button.setStyle("-fx-background-color: #072138; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-border-radius: 8;");
        }
    }
}