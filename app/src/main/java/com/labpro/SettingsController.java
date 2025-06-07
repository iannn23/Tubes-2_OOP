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
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.lang.reflect.Method;
import java.net.URL;
import java.net.URLClassLoader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

import com.labpro.datastore.*;
import com.labpro.model.*;
import com.fasterxml.jackson.core.type.TypeReference;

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
    
    // Data Store Integration
    private DataStoreManager dataStoreManager;
    private Properties applicationConfig;
    private List<String> activePlugins;
    private Map<String, URLClassLoader> loadedPlugins;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComponents();
        initializeDataStore();
        loadApplicationConfiguration();
        updateSystemInformation();
        
        System.out.println("Settings Controller initialized successfully with Data Store integration");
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
        activePlugins = new ArrayList<>();
        loadedPlugins = new HashMap<>();
        
        // Default active plugins (dummy))
        activePlugins.add("Analytics Plugin");
        activePlugins.add("Driver Simulator");
        activePlugins.add("Report Generator");
    }
    
    /**
     * Initialize Data Store Manager
     */
    private void initializeDataStore() {
        try {
            // Load configuration dari file properties jika ada
            loadConfigFromFile();
            
            String dataLocation = applicationConfig.getProperty("data.location", 
                System.getProperty("user.home") + File.separator + "OWCA_Data");
            String dataFormat = applicationConfig.getProperty("data.format", "JSON");
            
            dataStoreManager = new DataStoreManager(dataLocation, dataFormat);
            
            System.out.println("Data Store Manager initialized - Location: " + dataLocation + ", Format: " + dataFormat);
        } catch (Exception e) {
            System.err.println("Error initializing Data Store: " + e.getMessage());
            // Fallback ke default
            String defaultLocation = System.getProperty("user.home") + File.separator + "OWCA_Data";
            dataStoreManager = new DataStoreManager(defaultLocation, "JSON");
        }
    }

    private void loadApplicationConfiguration() {
        try {
            // Set field values dari configuration
            String dataLocation = applicationConfig.getProperty("data.location", 
                System.getProperty("user.home") + File.separator + "OWCA_Data");
            dataLocationField.setText(dataLocation);
            
            String dataFormat = applicationConfig.getProperty("data.format", "JSON");
            dataFormatComboBox.setValue(dataFormat);
            
            // Load saved preferences
            autoSaveCheckBox.setSelected(Boolean.parseBoolean(
                applicationConfig.getProperty("app.autosave", "true")));
            notificationCheckBox.setSelected(Boolean.parseBoolean(
                applicationConfig.getProperty("app.notification", "true")));
            autoBackupCheckBox.setSelected(Boolean.parseBoolean(
                applicationConfig.getProperty("app.autobackup", "false")));
            backupIntervalComboBox.setValue(
                applicationConfig.getProperty("app.backup.interval", "Mingguan"));
            
            System.out.println("Application configuration loaded successfully");
        } catch (Exception e) {
            System.err.println("Error loading application configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal memuat konfigurasi aplikasi: " + e.getMessage());
        }
    }
    
    /**
     * Load configuration dari file properties
     */
    private void loadConfigFromFile() {
        try {
            File configFile = new File("config/application.properties");
            if (configFile.exists()) {
                try (FileInputStream fis = new FileInputStream(configFile)) {
                    applicationConfig.load(fis);
                }
            }
        } catch (IOException e) {
            System.err.println("Error loading config file: " + e.getMessage());
        }
    }
    
    /**
     * Save configuration ke file properties
     */
    private void saveConfigToFile() {
        try {
            File configDir = new File("config");
            if (!configDir.exists()) {
                configDir.mkdirs();
            }
            
            File configFile = new File(configDir, "application.properties");
            try (FileOutputStream fos = new FileOutputStream(configFile)) {
                applicationConfig.store(fos, "OWCA Logistics Application Configuration");
            }
        } catch (IOException e) {
            System.err.println("Error saving config file: " + e.getMessage());
        }
    }
    
    /**
     * Update informasi sistem
     */
    private void updateSystemInformation() {
        Platform.runLater(() -> {
            // Java Version
            javaVersionLabel.setText(System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
            
            // Data Store Status dengan informasi detail
            String dataStoreStatus = "Aktif - " + dataFormatComboBox.getValue() + " Format";
            if (dataStoreManager != null) {
                if (dataStoreManager.testConnection()) {
                    Map<String, Integer> stats = dataStoreManager.getDataStatistics();
                    int totalRecords = stats.values().stream().mapToInt(Integer::intValue).sum();
                    dataStoreStatus += " (" + totalRecords + " records)";
                } else {
                    dataStoreStatus = "Error - Koneksi gagal";
                }
            }
            dataStoreStatusLabel.setText(dataStoreStatus);
            
            // Plugin Manager Status
            pluginManagerStatusLabel.setText("Aktif - " + activePlugins.size() + " plugin loaded");
            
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
            
            // Test apakah bisa buat subfolder untuk data files
            createDataSubdirectories(dataDir);
            
            // Simpan konfigurasi 
            applicationConfig.setProperty("data.location", dataLocation);
            applicationConfig.setProperty("data.format", dataFormat);
            applicationConfig.setProperty("app.autosave", String.valueOf(autoSaveCheckBox.isSelected()));
            applicationConfig.setProperty("app.notification", String.valueOf(notificationCheckBox.isSelected()));
            applicationConfig.setProperty("app.autobackup", String.valueOf(autoBackupCheckBox.isSelected()));
            applicationConfig.setProperty("app.backup.interval", backupIntervalComboBox.getValue());
            
            // Save ke file
            saveConfigToFile();
            
            // Reinitialize Data Store Manager dengan lokasi baru
            dataStoreManager.updateConfiguration(dataLocation, dataFormat);
            
            // Update system information
            updateSystemInformation();
            
            showSuccessAlert("Sukses", "Konfigurasi data store berhasil disimpan!\n" +
                "Lokasi: " + dataLocation + "\n" +
                "Format: " + dataFormat);
            System.out.println("Data configuration saved - Location: " + dataLocation + ", Format: " + dataFormat);
            
        } catch (Exception e) {
            System.err.println("Error saving data configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal menyimpan konfigurasi: " + e.getMessage());
        }
    }
    
    /**
     * Buat subdirectories untuk data files dan validasi akses
     */
    private void createDataSubdirectories(File dataDir) throws IOException {
        // Test write permission dengan membuat file temporary
        File testFile = new File(dataDir, "test.tmp");
        if (!testFile.createNewFile()) {
            throw new IOException("Tidak dapat membuat file di direktori: " + dataDir.getAbsolutePath());
        }
        
        // Test read permission
        if (!testFile.canRead()) {
            testFile.delete();
            throw new IOException("Tidak dapat membaca file di direktori: " + dataDir.getAbsolutePath());
        }
        
        // Test delete permission
        if (!testFile.delete()) {
            throw new IOException("Tidak dapat menghapus file di direktori: " + dataDir.getAbsolutePath());
        }
        
        // Buat struktur file data jika belum ada (akan dibuat otomatis oleh repository saat pertama kali save)
        String[] dataFiles = {"kurir", "parsel", "pengiriman", "akun"};
        String extension = "XML".equalsIgnoreCase(dataFormatComboBox.getValue()) ? ".xml" : ".json";
        
        for (String dataFile : dataFiles) {
            File file = new File(dataDir, dataFile + extension);
            if (!file.exists()) {
                // Buat file kosong dengan format yang sesuai
                try {
                    if (extension.equals(".json")) {
                        java.nio.file.Files.write(file.toPath(), "[]".getBytes());
                    } else {
                        java.nio.file.Files.write(file.toPath(), 
                            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<List></List>".getBytes());
                    }
                } catch (Exception e) {
                    System.err.println("Warning: Could not create initial data file " + file.getName() + ": " + e.getMessage());
                }
            }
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
                
                // Reset preferences
                autoSaveCheckBox.setSelected(true);
                notificationCheckBox.setSelected(true);
                autoBackupCheckBox.setSelected(false);
                backupIntervalComboBox.setValue("Mingguan");
                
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
     * Load plugin menggunakan Java Reflection dan Class Loader
     */
    @FXML
    private void loadPlugin() {
        try {
            String pluginPath = pluginFileField.getText().trim();
            
            if (pluginPath.isEmpty()) {
                showWarningAlert("Peringatan", "Silakan pilih file plugin JAR terlebih dahulu!");
                return;
            }
            
            File pluginFile = new File(pluginPath);
            if (!pluginFile.exists() || !pluginFile.isFile()) {
                showErrorAlert("Error", "File plugin tidak ditemukan atau tidak valid!");
                return;
            }
            
            if (!pluginPath.toLowerCase().endsWith(".jar")) {
                showErrorAlert("Error", "File harus berformat .jar!");
                return;
            }
            
            String pluginName = pluginFile.getName().replace(".jar", "");
            
            showLoadingDialog("Loading Plugin", "Sedang memuat plugin " + pluginName + "...");
            
            // Load JAR menggunakan reflection
            URLClassLoader classLoader = new URLClassLoader(
                new URL[]{pluginFile.toURI().toURL()},
                this.getClass().getClassLoader()
            );
            
            // Scan JAR untuk mencari class plugin
            String mainClassName = findPluginMainClass(pluginFile);
            if (mainClassName == null) {
                showErrorAlert("Error", "Plugin tidak memiliki main class yang valid!");
                return;
            }
            
            // Load class dan instance
            Class<?> pluginClass = classLoader.loadClass(mainClassName);
            Object pluginInstance = pluginClass.getDeclaredConstructor().newInstance();
            
            // Coba panggil method initialize jika ada
            try {
                Method initMethod = pluginClass.getMethod("initialize");
                initMethod.invoke(pluginInstance);
            } catch (NoSuchMethodException e) {
                // Method initialize tidak wajib ada
                System.out.println("Plugin tidak memiliki method initialize, skip...");
            }
            
            // Simpan plugin yang loaded
            loadedPlugins.put(pluginName, classLoader);
            activePlugins.add(pluginName + " Plugin");
            
            // Simpan info plugin ke configuration
            applicationConfig.setProperty("plugins." + pluginName + ".path", pluginPath);
            applicationConfig.setProperty("plugins." + pluginName + ".loaded", "true");
            saveConfigToFile();
            
            pluginFileField.clear();
            
            // Update system information
            updateSystemInformation();
            
            showSuccessAlert("Sukses", "Plugin '" + pluginName + "' berhasil dimuat!\n" +
                "Main Class: " + mainClassName);
            System.out.println("Plugin loaded successfully: " + pluginName + " (" + mainClassName + ")");
            
        } catch (Exception e) {
            System.err.println("Error loading plugin: " + e.getMessage());
            showErrorAlert("Error", "Gagal memuat plugin: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Scan JAR file untuk mencari main class plugin
     */
    private String findPluginMainClass(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                
                if (name.endsWith(".class") && !name.contains("$")) {
                    String className = name.replace("/", ".").replace(".class", "");
                    
                    // Cari class yang mengandung kata "Plugin" atau "Main"
                    if (className.toLowerCase().contains("plugin") || 
                        className.toLowerCase().contains("main")) {
                        return className;
                    }
                }
            }
            
            // Jika tidak ditemukan, cari class pertama yang bukan inner class
            entries = jar.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                
                if (name.endsWith(".class") && !name.contains("$")) {
                    return name.replace("/", ".").replace(".class", "");
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error scanning JAR file: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Unload plugin yang dipilih
     */
    @FXML
    private void unloadPlugin(javafx.event.ActionEvent event) {
        try {
            Button sourceButton = (Button) event.getSource();
            String pluginId = (String) sourceButton.getUserData();
            
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Unload Plugin");
            confirmation.setHeaderText("Unload Plugin");
            confirmation.setContentText("Apakah Anda yakin ingin meng-unload plugin ini?\n" +
                "Fitur yang disediakan plugin akan tidak tersedia.");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                
                // Unload dari memory
                String pluginName = pluginId.replace("-", " ");
                URLClassLoader classLoader = loadedPlugins.get(pluginName);
                if (classLoader != null) {
                    try {
                        classLoader.close();
                        loadedPlugins.remove(pluginName);
                    } catch (IOException e) {
                        System.err.println("Error closing class loader: " + e.getMessage());
                    }
                }
                
                // Remove dari list
                activePlugins.removeIf(plugin -> plugin.toLowerCase().contains(pluginId));
                
                // Update configuration
                applicationConfig.remove("plugins." + pluginName + ".loaded");
                saveConfigToFile();
                
                // Update system information
                updateSystemInformation();
                
                showSuccessAlert("Sukses", "Plugin berhasil di-unload!");
                System.out.println("Plugin unloaded: " + pluginId);
            }
            
        } catch (Exception e) {
            System.err.println("Error unloading plugin: " + e.getMessage());
            showErrorAlert("Error", "Gagal meng-unload plugin: " + e.getMessage());
        }
    }
    
    /**
     * Backup data aplikasi menggunakan Data Store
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
                
                Thread backupThread = new Thread(() -> {
                    try {
                        Thread.sleep(1000); 
                        
                        Platform.runLater(() -> {
                            try {
                                // Backup dengan timestamp
                                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                                String backupFolderName = "OWCA_Data_" + timestamp;
                                
                                // Copy the data directory
                                copyDirectory(new File(dataStoreManager.getDataLocation()), 
                                    new File(backupLocation, backupFolderName));
                                
                                showSuccessAlert("Sukses", 
                                    "Data berhasil dibackup ke:\n" + 
                                    backupLocation.getAbsolutePath() + File.separator + backupFolderName);
                                    
                                System.out.println("Data backup completed: " + backupLocation.getAbsolutePath());
                            } catch (Exception e) {
                                showErrorAlert("Error", "Gagal membackup data: " + e.getMessage());
                            }
                        });
                        
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                
                backupThread.start();
            }
            
        } catch (Exception e) {
            System.err.println("Error backing up data: " + e.getMessage());
            showErrorAlert("Error", "Gagal membackup data: " + e.getMessage());
        }
    }
    
    /**
     * Copy directory recursively
     */
    private void copyDirectory(File source, File target) throws IOException {
        if (!target.exists()) {
            target.mkdirs();
        }
        
        if (source.isDirectory()) {
            String[] files = source.list();
            if (files != null) {
                for (String file : files) {
                    copyDirectory(new File(source, file), new File(target, file));
                }
            }
        } else {
            // Copy file
            try (FileInputStream fis = new FileInputStream(source);
                 FileOutputStream fos = new FileOutputStream(target)) {
                
                byte[] buffer = new byte[1024];
                int length;
                while ((length = fis.read(buffer)) > 0) {
                    fos.write(buffer, 0, length);
                }
            }
        }
    }
    
    /**
     * Restore data aplikasi
     */
    @FXML
    private void restoreData() {
        try {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Folder Backup untuk Restore");
            
            Stage stage = (Stage) btnRestoreData.getScene().getWindow();
            File backupFolder = directoryChooser.showDialog(stage);
            
            if (backupFolder != null) {
                Alert confirmation = new Alert(Alert.AlertType.WARNING);
                confirmation.setTitle("Konfirmasi Restore");
                confirmation.setHeaderText("Restore Data");
                confirmation.setContentText("PERINGATAN: Proses restore akan mengganti semua data yang ada.\n" +
                    "Apakah Anda yakin ingin melanjutkan?");
                
                Optional<ButtonType> result = confirmation.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {

                    showLoadingDialog("Restore Data", "Sedang merestore data dari backup...");
                    
                    Thread restoreThread = new Thread(() -> {
                        try {
                            Thread.sleep(2000); // Simulate processing
                            
                            Platform.runLater(() -> {
                                try {
                                    // Copy backup to current data location
                                    File currentDataLocation = new File(dataStoreManager.getDataLocation());
                                    copyDirectory(backupFolder, currentDataLocation);
                                    
                                    showSuccessAlert("Sukses", "Data berhasil direstore dari backup!");
                                    System.out.println("Data restore completed from: " + backupFolder.getAbsolutePath());
                                } catch (Exception e) {
                                    showErrorAlert("Error", "Gagal merestore data: " + e.getMessage());
                                }
                            });
                            
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    });
                    
                    restoreThread.start();
                }
            }
            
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
                
                // Clear temporary files
                File tempDir = new File(System.getProperty("java.io.tmpdir"));
                File[] tempFiles = tempDir.listFiles((dir, name) -> name.startsWith("OWCA_"));
                if (tempFiles != null) {
                    for (File tempFile : tempFiles) {
                        tempFile.delete();
                    }
                }
                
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
                
                // Reset data configuration
                resetDataConfiguration();
                
                // Reset preferences
                autoSaveCheckBox.setSelected(true);
                notificationCheckBox.setSelected(true);
                autoBackupCheckBox.setSelected(false);
                backupIntervalComboBox.setValue("Mingguan");
                
                // Unload semua plugin
                for (URLClassLoader classLoader : loadedPlugins.values()) {
                    try {
                        classLoader.close();
                    } catch (IOException e) {
                        System.err.println("Error closing class loader during reset: " + e.getMessage());
                    }
                }
                loadedPlugins.clear();
                
                // Reset active plugins list
                activePlugins.clear();
                activePlugins.add("Analytics Plugin");
                activePlugins.add("Driver Simulator");
                activePlugins.add("Report Generator");
                
                // Clear configuration
                applicationConfig.clear();
                saveConfigToFile();
                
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
    
    // Getters untuk akses dari controller lain
    public Properties getApplicationConfig() {
        return applicationConfig;
    }

    public List<String> getActivePlugins() {
        return new ArrayList<>(activePlugins);
    }
    
    public DataStoreManager getDataStoreManager() {
        return dataStoreManager;
    }
    
    // Button hover effects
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
    
    public void printDataStoreDebugInfo() {
        if (dataStoreManager != null) {
            dataStoreManager.printDebugInfo();
        } else {
            System.out.println("Data Store Manager is not initialized");
        }
    }
    
    /**
     * Method untuk mendapatkan konfigurasi sebagai Map untuk controller lain
     */
    public Map<String, String> getCurrentConfiguration() {
        Map<String, String> config = new HashMap<>();
        config.put("data.location", dataLocationField.getText());
        config.put("data.format", dataFormatComboBox.getValue());
        config.put("app.autosave", String.valueOf(autoSaveCheckBox.isSelected()));
        config.put("app.notification", String.valueOf(notificationCheckBox.isSelected()));
        config.put("app.autobackup", String.valueOf(autoBackupCheckBox.isSelected()));
        config.put("app.backup.interval", backupIntervalComboBox.getValue());
        return config;
    }
    
    /**
     * Inner class untuk mengelola Data Store
     */
    public static class DataStoreManager {
        private String dataLocation;
        private String dataFormat;
        private KurirRepository kurirRepository;
        private ParselRepository parselRepository;
        private PengirimanRepository pengirimanRepository;
        private AkunRepository akunRepository;
        
        public DataStoreManager(String dataLocation, String dataFormat) {
            this.dataLocation = dataLocation;
            this.dataFormat = dataFormat;
            
            File dataDir = new File(dataLocation);
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    throw new RuntimeException("Failed to create data directory: " + dataLocation);
                }
            }
            
            initializeRepositories();
        }
        
        /**
         * Initialize repositories 
         */
        private void initializeRepositories() {
            if ("XML".equalsIgnoreCase(dataFormat)) {
                this.kurirRepository = new KurirRepository(
                    new XMLAdapter<>(new TypeReference<List<Kurir>>() {}), dataLocation, dataFormat);
                this.parselRepository = new ParselRepository(
                    new XMLAdapter<>(new TypeReference<List<Parsel>>() {}), dataLocation, dataFormat);
                this.pengirimanRepository = new PengirimanRepository(
                    new XMLAdapter<>(new TypeReference<List<Pengiriman>>() {}), dataLocation, dataFormat);
                this.akunRepository = new AkunRepository(
                    new XMLAdapter<>(new TypeReference<List<Akun>>() {}), dataLocation, dataFormat);
            } else {
                // Default to JSON
                this.kurirRepository = new KurirRepository(
                    new JSONAdapter<>(new TypeReference<List<Kurir>>() {}), dataLocation, dataFormat);
                this.parselRepository = new ParselRepository(
                    new JSONAdapter<>(new TypeReference<List<Parsel>>() {}), dataLocation, dataFormat);
                this.pengirimanRepository = new PengirimanRepository(
                    new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {}), dataLocation, dataFormat);
                this.akunRepository = new AkunRepository(
                    new JSONAdapter<>(new TypeReference<List<Akun>>() {}), dataLocation, dataFormat);
            }
        }
        
        /**
         * Update data location dan format
         */
        public void updateConfiguration(String newDataLocation, String newDataFormat) {
            this.dataLocation = newDataLocation;
            this.dataFormat = newDataFormat;
            
            File dataDir = new File(dataLocation);
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    throw new RuntimeException("Failed to create data directory: " + dataLocation);
                }
            }
            
            initializeRepositories();
        }
        
        public String getDataLocation() {
            return dataLocation;
        }
        
        public String getDataFormat() {
            return dataFormat;
        }
        
        public KurirRepository getKurirRepository() {
            return kurirRepository;
        }
        
        public ParselRepository getParselRepository() {
            return parselRepository;
        }
        
        public PengirimanRepository getPengirimanRepository() {
            return pengirimanRepository;
        }
        
        public AkunRepository getAkunRepository() {
            return akunRepository;
        }
        
        /**
         * Test koneksi ke data store
         */
        public boolean testConnection() {
            try {
                kurirRepository.findAll();
                parselRepository.findAll();
                pengirimanRepository.findAll();
                akunRepository.findAll();
                return true;
            } catch (Exception e) {
                System.err.println("Data store connection test failed: " + e.getMessage());
                return false;
            }
        }
        
        /**
         * Get statistik data store
         */
        public Map<String, Integer> getDataStatistics() {
            Map<String, Integer> stats = new HashMap<>();
            try {
                stats.put("kurir", kurirRepository.findAll().size());
                stats.put("parsel", parselRepository.findAll().size());
                stats.put("pengiriman", pengirimanRepository.findAll().size());
                stats.put("akun", akunRepository.findAll().size());
            } catch (Exception e) {
                System.err.println("Error getting data statistics: " + e.getMessage());
                stats.put("kurir", 0);
                stats.put("parsel", 0);
                stats.put("pengiriman", 0);
                stats.put("akun", 0);
            }
            return stats;
        }
        
        /**
         * Get info tentang file yang digunakan
         */
        public Map<String, String> getFileInfo() {
            Map<String, String> info = new HashMap<>();
            info.put("kurir", kurirRepository.getFilePath());
            info.put("parsel", parselRepository.getFilePath());
            info.put("pengiriman", pengirimanRepository.getFilePath());
            info.put("akun", akunRepository.getFilePath());
            return info;
        }
        
        /**
         * Validate data directory struktur
         */
        public boolean validateDataDirectory() {
            File dataDir = new File(dataLocation);
            if (!dataDir.exists() || !dataDir.isDirectory()) {
                return false;
            }
            
            if (!dataDir.canRead() || !dataDir.canWrite()) {
                return false;
            }
            
            return true;
        }
        
        /**
         * Debug method untuk mencetak informasi detail data store
         */
        public void printDebugInfo() {
            System.out.println("=== DATA STORE DEBUG INFO ===");
            System.out.println("Data Location: " + dataLocation);
            System.out.println("Data Format: " + dataFormat);
            System.out.println("Directory exists: " + new File(dataLocation).exists());
            System.out.println("Directory readable: " + new File(dataLocation).canRead());
            System.out.println("Directory writable: " + new File(dataLocation).canWrite());
            
            Map<String, String> fileInfo = getFileInfo();
            System.out.println("File paths:");
            fileInfo.forEach((key, value) -> {
                File file = new File(value);
                System.out.println("  " + key + ": " + value + " (exists: " + file.exists() + ")");
            });
            
            Map<String, Integer> stats = getDataStatistics();
            System.out.println("Record counts:");
            stats.forEach((key, value) -> System.out.println("  " + key + ": " + value));
            
            System.out.println("Connection test: " + testConnection());
            System.out.println("==============================");
        }
    }
}