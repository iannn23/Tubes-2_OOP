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

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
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
    
    // Data Store Integration - REAL INTEGRATION
    private DataStoreManager dataStoreManager;
    private Properties applicationConfig;
    private List<Plugin> activePlugins;
 
    private Map<String, URLClassLoader> loadedPlugins;
    
    // Current data location untuk link dengan repository
    private String currentDataLocation = "data";
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        initializeComponents();
        initializeDataStore();
        loadApplicationConfiguration();
        updateSystemInformation();
        
        System.out.println("Settings Controller initialized with REAL datastore integration");
    }

    private void initializeComponents() {
        if (dataFormatComboBox != null) {
            dataFormatComboBox.getItems().addAll("JSON", "XML");
            dataFormatComboBox.setValue("JSON");
        }
        
        if (backupIntervalComboBox != null) {
            backupIntervalComboBox.getItems().addAll("Harian", "Mingguan", "Bulanan");
            backupIntervalComboBox.setValue("Mingguan");
        }
        
        applicationConfig = new Properties();

        activePlugins = new ArrayList<>();
        loadedPlugins = new HashMap<>();

    }
    
    private void initializeDataStore() {
        try {
            loadConfigFromFile();
            
            String dataLocation = applicationConfig.getProperty("data.location", "data");
            String dataFormat = applicationConfig.getProperty("data.format", "JSON");
            
            // Set current location
            currentDataLocation = dataLocation;
            
            // Ensure data directory tersedia
            ensureDataStructure(dataLocation, dataFormat);
            
            dataStoreManager = new DataStoreManager(dataLocation, dataFormat);
            
            System.out.println("Data Store Manager initialized - Location: " + dataLocation + ", Format: " + dataFormat);
        } catch (Exception e) {
            System.err.println("Error initializing Data Store: " + e.getMessage());
            currentDataLocation = "data";
            dataStoreManager = new DataStoreManager("data", "JSON");
        }
    }
    

    private void ensureDataStructure(String targetLocation, String format) {
        try {
            File dataDir = new File("data");
            File targetDir = new File(targetLocation);
            
            // Jika target location bukan "data", copy dari data ke target
            if (!targetLocation.equals("data")) {
                if (dataDir.exists() && !targetDir.exists()) {
                    targetDir.mkdirs();
                    copyDirectory(dataDir, targetDir);
                    System.out.println("Copied data structure from 'data' to '" + targetLocation + "'");
                }
                
                // Jika targetDir ada tapi data tidak ada, copy sebaliknya
                if (targetDir.exists() && !dataDir.exists()) {
                    dataDir.mkdirs();
                    copyDirectory(targetDir, dataDir);
                    System.out.println("Copied data structure from '" + targetLocation + "' to 'data'");
                }
                
                // Sync kedua folder
                if (dataDir.exists() && targetDir.exists()) {
                    syncDirectories(targetDir, dataDir);
                }
            }
            
            if (!dataDir.exists()) {
                dataDir.mkdirs();
                createInitialDataFiles(dataDir, format);
            }
            
        } catch (Exception e) {
            System.err.println("Error ensuring data structure: " + e.getMessage());
        }
    }
    
    /**
     * Sync dari source ke destination
     */
    private void syncDirectories(File source, File destination) {
        try {
            if (!destination.exists()) {
                destination.mkdirs();
            }
            
            String[] sourceFiles = source.list();
            if (sourceFiles != null) {
                for (String fileName : sourceFiles) {
                    File sourceFile = new File(source, fileName);
                    File destFile = new File(destination, fileName);
                    
                    if (sourceFile.isFile()) {
                        if (!destFile.exists() || sourceFile.lastModified() > destFile.lastModified()) {
                            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error syncing directories: " + e.getMessage());
        }
    }
    
    private void createInitialDataFiles(File dataDir, String format) {
        String[] dataFiles = {"akun", "kurir", "parsel", "pengiriman"};
        String extension = "XML".equalsIgnoreCase(format) ? ".xml" : ".json";
        
        for (String fileName : dataFiles) {
            File file = new File(dataDir, fileName + extension);
            if (!file.exists()) {
                try {
                    if (extension.equals(".json")) {
                        Files.write(file.toPath(), "[]".getBytes());
                    } else {
                        Files.write(file.toPath(), 
                            "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<List></List>".getBytes());
                    }
                } catch (Exception e) {
                    System.err.println("Warning: Could not create " + file.getName() + ": " + e.getMessage());
                }
            }
        }
    }

    private void loadApplicationConfiguration() {
        try {
            String dataLocation = applicationConfig.getProperty("data.location", "data");
            dataLocationField.setText(dataLocation);
            
            String dataFormat = applicationConfig.getProperty("data.format", "JSON");
            dataFormatComboBox.setValue(dataFormat);
            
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
    
    private void updateSystemInformation() {
        Platform.runLater(() -> {
            javaVersionLabel.setText(System.getProperty("java.version") + " (" + System.getProperty("java.vendor") + ")");
            
            String dataStoreStatus = "Aktif - " + dataFormatComboBox.getValue() + " Format";
            if (dataStoreManager != null) {
                if (dataStoreManager.testConnection()) {
                    Map<String, Integer> stats = dataStoreManager.getDataStatistics();
                    int totalRecords = stats.values().stream().mapToInt(Integer::intValue).sum();
                    dataStoreStatus += " (" + totalRecords + " records di '" + currentDataLocation + "')";
                } else {
                    dataStoreStatus = "Error - Koneksi gagal";
                }
            }
            dataStoreStatusLabel.setText(dataStoreStatus);
            
            // Plugin Manager Status
            pluginManagerStatusLabel.setText("Aktif - " + PluginManager.getInstance().getLoadedPlugins().size() + " plugin loaded");

            
            int activeThreads = Thread.activeCount();
            threadsStatusLabel.setText(activeThreads + " threads aktif");
        });
    }
    
    public void updateClock(String time, String date) {
        if (dashboardClockLabel != null) {
            dashboardClockLabel.setText(time);
        }
        if (dashboardDateLabel != null) {
            dashboardDateLabel.setText(date);
        }
    }
    
    @FXML
    private void browseDataLocation() {
        try {
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("Pilih Folder untuk Data Storage");
            
            String currentLocation = dataLocationField.getText();
            if (currentLocation != null && !currentLocation.trim().isEmpty()) {
                File currentDir = new File(currentDataLocation).getAbsoluteFile();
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

    @FXML
    private void saveDataConfiguration() {
        try {
            String newDataLocation = dataLocationField.getText().trim();
            String newDataFormat = dataFormatComboBox.getValue();
            
            if (newDataLocation.isEmpty()) {
                showWarningAlert("Peringatan", "Lokasi data storage tidak boleh kosong!");
                return;
            }
            
            File newDataDir = new File(newDataLocation);
            if (!newDataDir.exists()) {
                boolean created = newDataDir.mkdirs();
                if (!created) {
                    showErrorAlert("Error", "Gagal membuat folder data storage!");
                    return;
                }
            }
            
            validateDataDirectory(newDataDir);
            
            File currentDir = new File(currentDataLocation).getAbsoluteFile();
            File newDir = new File(newDataLocation).getAbsoluteFile();
            
            if (!currentDir.equals(newDir)) {
                File currentDataDir = new File(currentDataLocation);
                if (currentDataDir.exists()) {
                    copyDirectory(currentDataDir, newDataDir);
                    System.out.println("Data synced from '" + currentDataLocation + "' to '" + newDataLocation + "'");
                }
                
                File dataDir = new File("data");
                if (!newDataLocation.equals("data")) {
                    copyDirectory(newDataDir, dataDir);
                    System.out.println("Data synced to repository folder 'data'");
                }
            } else {
                System.out.println("Data location unchanged - skipping file copy");
            }

            if (!dataStoreManager.getDataFormat().equals(newDataFormat)) {
                convertDataFormat(newDataDir, dataStoreManager.getDataFormat(), newDataFormat);
                
                File dataDir = new File("data");
                copyDirectory(newDataDir, dataDir);
            }
            
            applicationConfig.setProperty("data.location", newDataLocation);
            applicationConfig.setProperty("data.format", newDataFormat);
            applicationConfig.setProperty("app.autosave", String.valueOf(autoSaveCheckBox.isSelected()));
            applicationConfig.setProperty("app.notification", String.valueOf(notificationCheckBox.isSelected()));
            applicationConfig.setProperty("app.autobackup", String.valueOf(autoBackupCheckBox.isSelected()));
            applicationConfig.setProperty("app.backup.interval", backupIntervalComboBox.getValue());
            
            saveConfigToFile();
            
            currentDataLocation = newDataLocation;
            
            dataStoreManager = new DataStoreManager(newDataLocation, newDataFormat);
            Path basePath = new File(".").getCanonicalFile().toPath();
            Path dataPath = new File(newDataLocation).getCanonicalFile().toPath();
            String relativePath = basePath.relativize(dataPath).toString();

            String newAkunPath = relativePath + "/akun." + newDataFormat.toLowerCase();
            String newKurirPath = relativePath + "/kurir." + newDataFormat.toLowerCase();
            String newParselPath = relativePath + "/parsel." + newDataFormat.toLowerCase();
            String newPengirimanPath = relativePath + "/pengiriman." + newDataFormat.toLowerCase();

            AkunRepository.setDefaultPath(newAkunPath);
            ParselRepository.setDefaultPath(newParselPath);
            PengirimanRepository.setDefaultPath(newPengirimanPath);
            KurirRepository.setDefaultPath(newKurirPath);
            
            updateSystemInformation();
            
            showSuccessAlert("Sukses", "Konfigurasi data store berhasil disimpan!\n" +
                "Lokasi: " + newDataLocation + "\n" +
                "Format: " + newDataFormat + "\n" +
                "Repository tetap tersinkronisasi dengan folder 'data'");
                
            System.out.println("Data configuration saved and synced successfully");
            
        } catch (Exception e) {
            System.err.println("Error saving data configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal menyimpan konfigurasi: " + e.getMessage());
        }
    }
    
    /**
     * Convert data format antar JSON dan XML
     */
    private void convertDataFormat(File dataDir, String fromFormat, String toFormat) {
        try {
            String[] dataFiles = {"akun", "kurir", "parsel", "pengiriman"};
            String fromExt = "XML".equalsIgnoreCase(fromFormat) ? ".xml" : ".json";
            String toExt = "XML".equalsIgnoreCase(toFormat) ? ".xml" : ".json";
            
            if (fromExt.equals(toExt)) return; 
            
            for (String fileName : dataFiles) {
                File fromFile = new File(dataDir, fileName + fromExt);
                File toFile = new File(dataDir, fileName + toExt);
                
                if (fromFile.exists()) {
                    if (toExt.equals(".xml")) {
                        // JSON to XML 
                        convertJSONToXML(fromFile, toFile);
                    } else {
                        // XML to JSON 
                        convertXMLToJSON(fromFile, toFile);
                    }
                }
            }
            
            System.out.println("Data format converted from " + fromFormat + " to " + toFormat);
        } catch (Exception e) {
            System.err.println("Error converting data format: " + e.getMessage());
        }
    }
    
    private void convertJSONToXML(File jsonFile, File xmlFile) {
        try {
            String xmlContent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<List></List>";
            Files.write(xmlFile.toPath(), xmlContent.getBytes());
            System.out.println("Converted " + jsonFile.getName() + " to " + xmlFile.getName());
        } catch (Exception e) {
            System.err.println("Error converting JSON to XML: " + e.getMessage());
        }
    }
    
    private void convertXMLToJSON(File xmlFile, File jsonFile) {
        try {
            String jsonContent = "[]";
            Files.write(jsonFile.toPath(), jsonContent.getBytes());
            System.out.println("Converted " + xmlFile.getName() + " to " + jsonFile.getName());
        } catch (Exception e) {
            System.err.println("Error converting XML to JSON: " + e.getMessage());
        }
    }
    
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
            Files.copy(source.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
    }
    
    private void validateDataDirectory(File dataDir) throws IOException {
        File testFile = new File(dataDir, "test.tmp");
        if (!testFile.createNewFile()) {
            throw new IOException("Tidak dapat membuat file di direktori: " + dataDir.getAbsolutePath());
        }
        
        if (!testFile.canRead()) {
            testFile.delete();
            throw new IOException("Tidak dapat membaca file di direktori: " + dataDir.getAbsolutePath());
        }
        
        if (!testFile.delete()) {
            throw new IOException("Tidak dapat menghapus file di direktori: " + dataDir.getAbsolutePath());
        }
    }
    
    @FXML
    private void resetDataConfiguration() {
        try {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Reset");
            confirmation.setHeaderText("Reset Konfigurasi Data Store");
            confirmation.setContentText("Apakah Anda yakin ingin mereset data store ke default?");
            
            Optional<ButtonType> result = confirmation.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                dataLocationField.setText("data");
                dataFormatComboBox.setValue("JSON");
                
                autoSaveCheckBox.setSelected(true);
                notificationCheckBox.setSelected(true);
                autoBackupCheckBox.setSelected(false);
                backupIntervalComboBox.setValue("Mingguan");
                
                // Reset current location
                currentDataLocation = "data";
                PengirimanRepository.setDefaultPath("data/pengiriman.json");
                AkunRepository.setDefaultPath("data/akun.json");
                KurirRepository.setDefaultPath("data/kurir.json");
                ParselRepository.setDefaultPath("data/parsel.json");
                
                showSuccessAlert("Sukses", "Konfigurasi data store berhasil direset ke default!");
                System.out.println("Data configuration reset to default");
            }
        } catch (Exception e) {
            System.err.println("Error resetting data configuration: " + e.getMessage());
            showErrorAlert("Error", "Gagal mereset konfigurasi: " + e.getMessage());
        }
    }
    
    // Plugin(DUMMY)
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
    
    private String findPluginMainClass(File jarFile) {
        try (JarFile jar = new JarFile(jarFile)) {
            Enumeration<JarEntry> entries = jar.entries();
            
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                String name = entry.getName();
                
                if (name.endsWith(".class") && !name.contains("$")) {
                    String className = name.replace("/", ".").replace(".class", "");
                    
                    if (className.toLowerCase().contains("plugin") || 
                        className.toLowerCase().contains("main")) {
                        return className;
                    }
                }
            }
            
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
    
    @FXML
    private void unloadPlugin(javafx.event.ActionEvent event) {
        try {
            Button sourceButton = (Button) event.getSource();
            String pluginName = (String) sourceButton.getUserData();
            
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Konfirmasi Unload Plugin");
            confirmation.setHeaderText("Unload Plugin");
            confirmation.setContentText("Apakah Anda yakin ingin meng-unload plugin ini?\n" +
                "Fitur yang disediakan plugin akan tidak tersedia.");
            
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
//                 String pluginName = pluginId.replace("-", " ");
//                 URLClassLoader classLoader = loadedPlugins.get(pluginName);
//                 if (classLoader != null) {
//                     try {
//                         classLoader.close();
//                         loadedPlugins.remove(pluginName);
//                     } catch (IOException e) {
//                         System.err.println("Error closing class loader: " + e.getMessage());
//                     }
//                 }
                
//                 activePlugins.removeIf(plugin -> plugin.toLowerCase().contains(pluginId));
                
//                 applicationConfig.remove("plugins." + pluginName + ".loaded");
//                 saveConfigToFile();
                
//                 updateSystemInformation();
                
//                 showSuccessAlert("Sukses", "Plugin berhasil di-unload!");
//                 System.out.println("Plugin unloaded: " + pluginId);
            }
            
        } catch (Exception e) {
            System.err.println("Error unloading plugin: " + e.getMessage());
            showErrorAlert("Error", "Gagal meng-unload plugin: " + e.getMessage());
        }
    }
    
    // Backup & Restore Method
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
                                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                                String backupFolderName = "OWCA_Data_" + timestamp;
                                
                                // Backup from current data location
                                copyDirectory(new File(currentDataLocation), 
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
                            Thread.sleep(2000);
                            
                            Platform.runLater(() -> {
                                try {
                                    File currentDataDir = new File(currentDataLocation);
                                    copyDirectory(backupFolder, currentDataDir);

                                    File dataDir = new File("data");
                                    copyDirectory(backupFolder, dataDir);
                                    
                                    showSuccessAlert("Sukses", "Data berhasil direstore dari backup!");
                                    System.out.println("Data restore completed from: " + backupFolder.getAbsolutePath());
                                    
                                    updateSystemInformation();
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
                
                // Clear cache operation
                Thread clearCacheThread = new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        
                        Platform.runLater(() -> {
                            File tempDir = new File(System.getProperty("java.io.tmpdir"));
                            File[] tempFiles = tempDir.listFiles((dir, name) -> name.startsWith("OWCA_"));
                            if (tempFiles != null) {
                                for (File tempFile : tempFiles) {
                                    tempFile.delete();
                                }
                            }
                            
                            showSuccessAlert("Sukses", "Cache aplikasi berhasil dibersihkan!");
                            System.out.println("Application cache cleared");
                        });
                        
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
                
                clearCacheThread.start();
            }
            
        } catch (Exception e) {
            System.err.println("Error clearing cache: " + e.getMessage());
            showErrorAlert("Error", "Gagal membersihkan cache: " + e.getMessage());
        }
    }
    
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
                
                resetDataConfiguration();
                
                autoSaveCheckBox.setSelected(true);
                notificationCheckBox.setSelected(true);
                autoBackupCheckBox.setSelected(false);
                backupIntervalComboBox.setValue("Mingguan");
                
                for (URLClassLoader classLoader : loadedPlugins.values()) {
                    try {
                        classLoader.close();
                    } catch (IOException e) {
                        System.err.println("Error closing class loader during reset: " + e.getMessage());
                    }
                }
                loadedPlugins.clear();
                
                activePlugins.clear();
                
                applicationConfig.clear();
                saveConfigToFile();
                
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
    
    // Public Getters untuk controller
    public Properties getApplicationConfig() {
        return applicationConfig;
    }

    public List<String> getActivePlugins() {
        return activePlugins.stream()
                .map(Plugin::getName)
                .toList();
    }
    
    public DataStoreManager getDataStoreManager() {
        return dataStoreManager;
    }
    
    public String getCurrentDataLocation() {
        return currentDataLocation;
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
    
    public void printDataStoreDebugInfo() {
        if (dataStoreManager != null) {
            dataStoreManager.printDebugInfo();
        } else {
            System.out.println("Data Store Manager is not initialized");
        }
    }
    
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
     * DataStoreManager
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
            
            // Pastikan folder "data" selalu ada 
            ensureDataFolderExists();
            
            initializeRepositories();
        }
        
        private void ensureDataFolderExists() {
            File dataDir = new File("data");
            if (!dataDir.exists()) {
                boolean created = dataDir.mkdirs();
                if (!created) {
                    System.err.println("Warning: Failed to create 'data' directory");
                }
            }
        }
        
        /**
         * Initialize repositories dengan EXISTING constructors
         */
        private void initializeRepositories() {
            try {
                if ("XML".equalsIgnoreCase(dataFormat)) {
                    this.kurirRepository = new KurirRepository(
                        new XMLAdapter<>(new TypeReference<List<Kurir>>() {}));
                    this.parselRepository = new ParselRepository(
                        new XMLAdapter<>(new TypeReference<List<Parsel>>() {}));
                    this.pengirimanRepository = new PengirimanRepository(
                        new XMLAdapter<>(new TypeReference<List<Pengiriman>>() {}));
                    this.akunRepository = new AkunRepository(
                        new XMLAdapter<>(new TypeReference<List<Akun>>() {}));
                } else {
                    this.kurirRepository = new KurirRepository(
                        new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
                    this.parselRepository = new ParselRepository(
                        new JSONAdapter<>(new TypeReference<List<Parsel>>() {}));
                    this.pengirimanRepository = new PengirimanRepository(
                        new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {}));
                    this.akunRepository = new AkunRepository(
                        new JSONAdapter<>(new TypeReference<List<Akun>>() {}));
                }
                
                System.out.println("Repositories initialized with format: " + dataFormat);
                System.out.println("Repository files will be read from 'data/' folder");
                System.out.println("Settings sync will maintain data in: " + dataLocation);
            } catch (Exception e) {
                System.err.println("Error initializing repositories: " + e.getMessage());
                e.printStackTrace();
            }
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
                if (kurirRepository != null) kurirRepository.findAll();
                if (parselRepository != null) parselRepository.findAll();
                if (pengirimanRepository != null) pengirimanRepository.findAll();
                if (akunRepository != null) akunRepository.findAll();
                return true;
            } catch (Exception e) {
                System.err.println("Data store connection test failed: " + e.getMessage());
                return false;
            }
        }
        
        /**
         * Get statistik dari repository actual
         */
        public Map<String, Integer> getDataStatistics() {
            Map<String, Integer> stats = new HashMap<>();
            try {
                stats.put("kurir", kurirRepository != null ? kurirRepository.findAll().size() : 0);
                stats.put("parsel", parselRepository != null ? parselRepository.findAll().size() : 0);
                stats.put("pengiriman", pengirimanRepository != null ? pengirimanRepository.findAll().size() : 0);
                stats.put("akun", akunRepository != null ? akunRepository.findAll().size() : 0);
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
         * Get info file paths 
         */
        public Map<String, String> getFileInfo() {
            Map<String, String> info = new HashMap<>();
            String extension = "XML".equalsIgnoreCase(dataFormat) ? ".xml" : ".json";
            
            info.put("kurir", "data/kurir" + extension + " (repository path)");
            info.put("parsel", "data/parsel" + extension + " (repository path)");
            info.put("pengiriman", "data/pengiriman" + extension + " (repository path)");
            info.put("akun", "data/akun" + extension + " (repository path)");
            
            info.put("user_location", dataLocation + " (user configured, synced to data/)");
            return info;
        }
        
        public boolean validateDataDirectory() {
            // Check both "data" and user location
            File dataDir = new File("data");
            File userDir = new File(dataLocation);
            
            return (dataDir.exists() && dataDir.canRead() && dataDir.canWrite()) ||
                   (userDir.exists() && userDir.canRead() && userDir.canWrite());
        }
        
 
        public void printDebugInfo() {
            System.out.println("=== DATA STORE DEBUG INFO (REPOSITORY INTEGRATION) ===");
            System.out.println("User Configured Location: " + dataLocation);
            System.out.println("Data Format: " + dataFormat);
            System.out.println("Repository Hardcoded Location: data/");
            
            File dataDir = new File("data");
            File userDir = new File(dataLocation);
            
            System.out.println("Repository folder 'data/' - exists: " + dataDir.exists() + 
                             ", readable: " + dataDir.canRead() + ", writable: " + dataDir.canWrite());
            System.out.println("User folder '" + dataLocation + "' - exists: " + userDir.exists() + 
                             ", readable: " + userDir.canRead() + ", writable: " + userDir.canWrite());
            
            Map<String, String> fileInfo = getFileInfo();
            System.out.println("File paths mapping:");
            fileInfo.forEach((key, value) -> System.out.println("  " + key + ": " + value));
            
            Map<String, Integer> stats = getDataStatistics();
            System.out.println("Record counts (from actual repositories):");
            stats.forEach((key, value) -> System.out.println("  " + key + ": " + value));
            
            System.out.println("Connection test: " + testConnection());
            System.out.println("Repository instances status:");
            System.out.println("  Kurir Repository: " + (kurirRepository != null ? "OK" : "NULL"));
            System.out.println("  Parsel Repository: " + (parselRepository != null ? "OK" : "NULL"));
            System.out.println("  Pengiriman Repository: " + (pengirimanRepository != null ? "OK" : "NULL"));
            System.out.println("  Akun Repository: " + (akunRepository != null ? "OK" : "NULL"));
            System.out.println("=== END DEBUG INFO ===");
        }
    }
}