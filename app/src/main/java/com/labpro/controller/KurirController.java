package com.labpro.controller;

import com.labpro.model.Kurir;
import com.labpro.model.Pengiriman;
import com.labpro.model.Parsel;
import com.labpro.model.Status;
import com.labpro.utils.SceneManager;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.fasterxml.jackson.core.type.TypeReference;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.geometry.Pos;
import javafx.animation.*;
import javafx.util.Duration;

import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class KurirController implements Initializable {

    @FXML private VBox pengirimanContainer;
    @FXML private Label lblKurirInfo;
    @FXML private Label lblTotalPengiriman;
    @FXML private Label lblMenunggu;
    @FXML private Label lblDikirim; 
    @FXML private Label lblSelesai;
    @FXML private Label lblPageInfo;
    @FXML private Button btnRefresh;
    @FXML private Button btnLaporan;
    @FXML private Button prevButton;
    @FXML private Button nextButton;
    @FXML private AnchorPane contentPane;
    @FXML private Button userButton;
    @FXML private MenuItem btnLogout;

    private ScheduledExecutorService notificationService;
    private LocalDateTime loginTime;
    private int totalParcelCount = 0;
    private boolean hasShownWelcomeNotification = false;
    
    private java.util.Set<String> processedPengirimanIds = new java.util.HashSet<>();

    private Kurir currentCourier;
    private PengirimanRepository pengirimanRepo;
    private KurirRepository kurirRepo;
    private ObservableList<Pengiriman> allShipments = FXCollections.observableArrayList();
    private static final int PAGE_SIZE = 5;
    private int currentPage = 0;

    private static final List<Status> SUPPORTED_STATUSES = Arrays.asList(
        Status.Menunggu_Kurir,
        Status.Dikirim,
        Status.Tiba_Di_Tujuan,
        Status.Gagal
    );

    public void setCurrentCourier(Kurir kurir) {
        this.currentCourier = kurir;
        this.loginTime = LocalDateTime.now();
        this.totalParcelCount = 0;
        this.hasShownWelcomeNotification = false;
        this.processedPengirimanIds.clear(); 
        
        System.out.println("=== KURIR LOGIN ===");
        System.out.println("Kurir: " + kurir.getNama());
        System.out.println("Login Time: " + loginTime);
        
        updateKurirInfo();
        loadShipments(0);
        updateStatistics();
        
        // Memulai sistem notifikasi
        startNotificationSystem();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        
        DataAdapter<List<Kurir>> kurirAdapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        kurirRepo = new KurirRepository(kurirAdapter);
        
        setupButtonHandlers();
        setupPaginationHandlers();
    }
    
    // Memulai sistem notifikasi
    private void startNotificationSystem() {
        // Stop existing service
        if (notificationService != null && !notificationService.isShutdown()) {
            notificationService.shutdown();
        }
        
        notificationService = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "NotificationThread-" + currentCourier.getNama());
            t.setDaemon(true);
            return t;
        });
        
        System.out.println("Starting notification system for: " + currentCourier.getNama());
        
        // Periksa parsel
        notificationService.schedule(() -> {
            try {
                checkForNewParcels();
            } catch (Exception e) {
                System.err.println("Error in parcel check: " + e.getMessage());
            }
        }, 0, TimeUnit.SECONDS);
                
        notificationService.scheduleAtFixedRate(() -> {
            try {
                checkForNewParcels();
            } catch (Exception e) {
                System.err.println("Error in notification service: " + e.getMessage());
            }
        }, 5, 3, TimeUnit.SECONDS);
    }
    
    private void checkForNewParcels() {
        try {
            List<Pengiriman> allPengiriman = pengirimanRepo.findAll();
            List<Pengiriman> newAssignments = allPengiriman.stream()
                .filter(p -> {
                    boolean hasKurir = p.getKurir() != null;
                    boolean isThisKurir = hasKurir && p.getKurir().getId().equals(currentCourier.getId());
                    boolean isWaiting = p.getStatus() == Status.Menunggu_Kurir;
                    boolean notYetProcessed = !processedPengirimanIds.contains(p.getNoResi());
                    boolean assignedAfterLogin = p.getTanggalDiperbarui() != null && !p.getTanggalDiperbarui().isBefore(loginTime);
                    return isThisKurir && isWaiting && notYetProcessed && assignedAfterLogin;
                })
                .collect(Collectors.toList());

            if (!newAssignments.isEmpty()) {
                int totalNewParcels = newAssignments.stream()
                    .mapToInt(p -> p.getListParsel() != null ? p.getListParsel().size() : 0)
                    .sum();

                if (totalNewParcels > 0) {
                    for (Pengiriman p : newAssignments) {
                        processedPengirimanIds.add(p.getNoResi());
                    }
                    Platform.runLater(() -> {
                        showNotification(newAssignments.size(), newAssignments);
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error in checkForNewParcels: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Tunjukkan notifikasi
    private void showNotification(int pengirimanBaruCount, List<Pengiriman> assignments) {
        VBox notification = new VBox();
        notification.setAlignment(Pos.CENTER);
        notification.setSpacing(8);
        notification.setPrefWidth(280);
        notification.setPrefHeight(85);
        notification.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #1e3a8a, #1e40af); " +
            "-fx-background-radius: 10; " +
            "-fx-padding: 16; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.4), 10, 0.5, 0, 3); " +
            "-fx-border-radius: 10; " +
            "-fx-border-color: rgba(255,255,255,0.3); " +
            "-fx-border-width: 1;"
        );

        Label title = new Label("[Notifikasi] Parsel Baru!");
        title.setStyle("-fx-font-size: 14; -fx-text-fill: white; -fx-font-weight: bold;");

        String countText = pengirimanBaruCount == 1 ? "1 Parsel baru ditugaskan" : pengirimanBaruCount + " Parsel baru ditugaskan";
        Label count = new Label(countText);
        count.setStyle("-fx-font-size: 12; -fx-text-fill: white;");

        String resiList = assignments.stream()
            .map(Pengiriman::getNoResi)
            .collect(Collectors.joining(", "));
        Label details = new Label("Resi: " + resiList);
        details.setStyle("-fx-font-size: 10; -fx-text-fill: #bfdbfe;");

        notification.getChildren().addAll(title, count, details);

        double rightX = 750;
        double topY = 90;
        notification.setLayoutX(rightX);
        notification.setLayoutY(topY);

        if (contentPane != null) {
            contentPane.getChildren().add(notification);
            notification.setOpacity(0);
            notification.setTranslateX(100);

            FadeTransition fade = new FadeTransition(Duration.millis(400), notification);
            fade.setFromValue(0);
            fade.setToValue(1);

            TranslateTransition slide = new TranslateTransition(Duration.millis(400), notification);
            slide.setFromX(100);
            slide.setToX(0);

            ParallelTransition entrance = new ParallelTransition(fade, slide);
            entrance.play();

            ScaleTransition pulse = new ScaleTransition(Duration.millis(800), notification);
            pulse.setFromX(1.0);
            pulse.setFromY(1.0);
            pulse.setToX(1.03);
            pulse.setToY(1.03);
            pulse.setCycleCount(2);
            pulse.setAutoReverse(true);
            pulse.setDelay(Duration.millis(500));
            pulse.play();

            PauseTransition autoRemove = new PauseTransition(Duration.seconds(6));
            autoRemove.setOnFinished(e -> removeNotification(notification));
            autoRemove.play();

            notification.setOnMouseClicked(e -> {
                removeNotification(notification);
                autoRemove.stop();
            });
        
            System.out.println("Notification berhasil ditampilkan!");
        } else {
            System.err.println("ContentPane is null - tidak bisa menampilkan notification!");
        }
    }
    
    private void removeNotification(VBox notification) {
        FadeTransition fade = new FadeTransition(Duration.millis(500), notification);
        fade.setFromValue(1);
        fade.setToValue(0);
        
        ScaleTransition scale = new ScaleTransition(Duration.millis(500), notification);
        scale.setFromX(1.0);
        scale.setFromY(1.0);
        scale.setToX(0.5);
        scale.setToY(0.5);
        
        ParallelTransition exit = new ParallelTransition(fade, scale);
        exit.setOnFinished(e -> {
            if (contentPane != null) {
                contentPane.getChildren().remove(notification);
            }
        });
        exit.play();
    }

    private void setupButtonHandlers() {
        if (btnRefresh != null) {
            btnRefresh.setOnAction(e -> handleRefresh());
        }
        if (btnLaporan != null) {
            btnLaporan.setOnAction(e -> generateReport());
        }
    }

    @FXML
    private void handleRefresh() {
        try {
            if (btnRefresh != null) {
                btnRefresh.setDisable(true);
                btnRefresh.setText("Loading...");
            }
            
            if (currentCourier != null) {
                System.out.println("=== MANUAL REFRESH - RESETTING NOTIFICATION TRACKING ===");
                processedPengirimanIds.clear();
                loginTime = LocalDateTime.now().minusMinutes(5); 
                System.out.println("Reset processed IDs and login time for testing");
                
                loadShipments(currentPage);
                updateStatistics();
            }
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Refresh");
            alert.setHeaderText("Data Berhasil Direfresh");
            alert.setContentText("Data pengiriman telah diperbarui.\nNotification tracking direset untuk testing.");
            alert.initModality(Modality.APPLICATION_MODAL);
            alert.showAndWait();
            
        } catch (Exception ex) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Error");
            errorAlert.setHeaderText("Gagal Refresh");
            errorAlert.setContentText("Terjadi kesalahan: " + ex.getMessage());
            errorAlert.showAndWait();
        } finally {
            if (btnRefresh != null) {
                btnRefresh.setDisable(false);
                btnRefresh.setText("Refresh");
            }
        }
    }

    private void setupPaginationHandlers() {
        if (nextButton != null) {
            nextButton.setOnAction(e -> {
                if ((currentPage + 1) * PAGE_SIZE < allShipments.size()) {
                    currentPage++;
                    loadShipments(currentPage);
                }
            });
        }

        if (prevButton != null) {
            prevButton.setOnAction(e -> {
                if (currentPage > 0) {
                    currentPage--;
                    loadShipments(currentPage);
                }
            });
        }
    }

    private void generateReport() {
        if (currentCourier == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Peringatan");
            alert.setHeaderText("Kurir Belum Dipilih");
            alert.setContentText("Silakan pilih kurir terlebih dahulu untuk membuat laporan.");
            alert.showAndWait();
            return;
        }
    
        try {
            StringBuilder report = new StringBuilder();
            report.append("LAPORAN PENGIRIMAN KURIR\n");
            report.append("========================\n\n");
            report.append("Nama Kurir: ").append(currentCourier.getNama()).append("\n");
            report.append("Total Pengiriman: ").append(getFilteredShipments().size()).append("\n\n");
            
            long menunggu = getFilteredShipments().stream().filter(p -> p.getStatus() == Status.Menunggu_Kurir).count();
            long dikirim = getFilteredShipments().stream().filter(p -> p.getStatus() == Status.Dikirim).count();
            long selesai = getFilteredShipments().stream().filter(p -> p.getStatus() == Status.Tiba_Di_Tujuan).count();
            long gagal = getFilteredShipments().stream().filter(p -> p.getStatus() == Status.Gagal).count();
            
            report.append("Detail Status:\n");
            report.append("- Menunggu Kurir: ").append(menunggu).append("\n");
            report.append("- Dikirim: ").append(dikirim).append("\n");
            report.append("- Tiba di Tujuan: ").append(selesai).append("\n");
            report.append("- Gagal: ").append(gagal).append("\n");
    
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Laporan Kurir");
            alert.setHeaderText("Laporan Pengiriman - " + currentCourier.getNama());
            alert.setContentText(report.toString());
            alert.getDialogPane().setPrefWidth(400);
            alert.showAndWait();
            
        } catch (Exception e) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("Error");
            errorAlert.setHeaderText("Gagal membuat laporan");
            errorAlert.setContentText("Terjadi kesalahan: " + e.getMessage());
            errorAlert.showAndWait();
        }
    }

    @FXML
    public void logoutHandler() {
        // Stop notifikasi jika pengguna logout
        if (notificationService != null && !notificationService.isShutdown()) {
            notificationService.shutdown();
            System.out.println("Notification service stopped");
        }
        
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Konfirmasi Keluar dari Akun");
        confirm.setHeaderText("Apakah Anda yakin ingin keluar dari akun anda?");
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Stage stage = (Stage) pengirimanContainer.getScene().getWindow();
            SceneManager sceneManager = new SceneManager(stage);
            sceneManager.showLoginPage();
        }
    }

    private void updateKurirInfo() {
        if (lblKurirInfo != null) {
            if (currentCourier != null) {
                lblKurirInfo.setText(currentCourier.getNama());
            } else {
                lblKurirInfo.setText("Belum dipilih");
            }
        }
    }

    private void updateStatistics() {
        if (currentCourier == null) return;
        
        List<Pengiriman> filteredShipments = getFilteredShipments();
        
        if (lblTotalPengiriman != null) {
            lblTotalPengiriman.setText(String.valueOf(filteredShipments.size()));
        }
        
        long menunggu = filteredShipments.stream().filter(p -> p.getStatus() == Status.Menunggu_Kurir).count();
        long dikirim = filteredShipments.stream().filter(p -> p.getStatus() == Status.Dikirim).count();
        long selesai = filteredShipments.stream().filter(p -> p.getStatus() == Status.Tiba_Di_Tujuan).count();
        
        if (lblMenunggu != null) {
            lblMenunggu.setText("Menunggu: " + menunggu);
        }
        if (lblDikirim != null) {
            lblDikirim.setText("Dikirim: " + dikirim);
        }
        if (lblSelesai != null) {
            lblSelesai.setText("Selesai: " + selesai);
        }
    }

    private List<Pengiriman> getFilteredShipments() {
        return pengirimanRepo.findAll().stream()
            .filter(p -> p.getKurir() != null 
                      && p.getKurir().getId().equals(currentCourier.getId())
                      && SUPPORTED_STATUSES.contains(p.getStatus()))
            .collect(Collectors.toList());
    }

    private void loadShipments(int pageIndex) {
        if (currentCourier == null) return;

        if (pengirimanContainer != null) {
            pengirimanContainer.getChildren().clear();
        }

        List<Pengiriman> filteredShipments = getFilteredShipments();
        allShipments.setAll(filteredShipments);

        int start = pageIndex * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, allShipments.size());

        for (int i = start; i < end; i++) {
            if (pengirimanContainer != null) {
                pengirimanContainer.getChildren().add(createPengirimanCard(allShipments.get(i)));
            }
        }

        updatePaginationControls(pageIndex, end);
        updateStatistics();
    }

    private void updatePaginationControls(int pageIndex, int end) {
        if (prevButton != null) {
            prevButton.setDisable(pageIndex == 0);
        }
        if (nextButton != null) {
            nextButton.setDisable(end >= allShipments.size());
        }

        int totalPages = (int) Math.ceil(allShipments.size() / (double) PAGE_SIZE);
        if (totalPages == 0) totalPages = 1;
        
        if (lblPageInfo != null) {
            lblPageInfo.setText("Halaman " + (pageIndex + 1) + " dari " + totalPages);
        }
    }

    private Node createPengirimanCard(Pengiriman p) {
        HBox box = new HBox();
        box.setSpacing(30);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20 10 20 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0.5, 0, 2);");

        Label noResi = new Label(p.getNoResi() != null ? p.getNoResi() : "N/A");
        noResi.setPrefWidth(150);
        noResi.setStyle("-fx-font-size: 12px; -fx-alignment: center;");

        Label penerima = new Label(p.getNamaPenerima() != null ? p.getNamaPenerima() : "N/A");
        penerima.setPrefWidth(180);
        penerima.setStyle("-fx-font-size: 12px; -fx-alignment: center;");

        Label alamat = new Label(p.getTujuan() != null ? p.getTujuan() : "N/A");
        alamat.setPrefWidth(200);
        alamat.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        alamat.setWrapText(true);

        String statusText = getStatusDisplayText(p.getStatus());
        Label status = createStatusLabel(statusText);
        status.setWrapText(true);

        HBox actionContainer = createActionButtons(p);
        actionContainer.setPrefWidth(200);

        box.getChildren().addAll(noResi, penerima, alamat, status, actionContainer);
        return box;
    }

    private String getStatusDisplayText(Status status) {
        if (status == null || !SUPPORTED_STATUSES.contains(status)) {
            return "Status Tidak Valid";
        }
        
        switch (status) {
            case Menunggu_Kurir:
                return "Menunggu Kurir";
            case Dikirim:
                return "Dikirim";
            case Tiba_Di_Tujuan:
                return "Tiba di Tujuan";
            case Gagal:
                return "Gagal";
            default:
                return "Status Tidak Valid";
        }
    }

    private Label createStatusLabel(String status) {
        Label statusLabel = new Label(status);
        String color = getStatusColor(status);
        statusLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold; -fx-alignment: center;");
        statusLabel.setPrefWidth(140.0);
        statusLabel.setTextAlignment(TextAlignment.CENTER);
        return statusLabel;
    }

    private String getStatusColor(String status) {
        switch (status.toLowerCase()) {
            case "menunggu kurir":
            case "menunggu":
                return "#FF9800"; 
            case "dikirim":
                return "#2196F3";
            case "tiba di tujuan":
            case "selesai":
                return "#4CAF50"; 
            case "gagal":
                return "#F44336"; 
            default:
                return "#666666"; 
        }
    }

    private HBox createActionButtons(Pengiriman p) {
        HBox container = new HBox(10);
        container.setStyle("-fx-alignment: center;");
    
        ComboBox<String> cmbStatus = new ComboBox<>();
        cmbStatus.setPrefWidth(120);
        
        Status currentStatus = p.getStatus();
        
        if (!SUPPORTED_STATUSES.contains(currentStatus)) {
            Label invalidLabel = new Label("Status Tidak Valid");
            invalidLabel.setStyle("-fx-text-fill: red;");
            container.getChildren().add(invalidLabel);
            return container;
        }
        
        List<Status> validNext = getValidNextStatuses(currentStatus);
        
        cmbStatus.getItems().clear();
        cmbStatus.getItems().add(getStatusDisplayText(currentStatus));

        for (Status status : validNext) {
            cmbStatus.getItems().add(getStatusDisplayText(status));
        }
        cmbStatus.setValue(getStatusDisplayText(currentStatus));

        ImageView iconEdit = new ImageView(new Image(getClass().getResource("/image/edit.png").toExternalForm()));
        iconEdit.setFitHeight(20);
        iconEdit.setFitWidth(20);
        Button btnEdit = new Button("", iconEdit);
        btnEdit.setOnAction(event -> {
            try {
                String selectedDisplayText = cmbStatus.getValue();
                Status newStatus = getStatusFromDisplayText(selectedDisplayText);
                
                if (newStatus != null && !newStatus.equals(currentStatus)) {
                    p.setStatus(newStatus);
                    p.addLogStatus(newStatus);
                    p.setTanggalDiperbarui(LocalDateTime.now());
                    
                    pengirimanRepo.update(p);  
                    
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Berhasil");
                    alert.setHeaderText("Status Berhasil Diperbarui");
                    alert.setContentText("Status pengiriman berhasil diubah menjadi: " + selectedDisplayText);
                    alert.showAndWait();
                    
                    loadShipments(currentPage);
                    updateStatistics();
                }
            } catch (Exception e) {
                Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                errorAlert.setTitle("Error");
                errorAlert.setHeaderText("Gagal update status");
                errorAlert.setContentText("Terjadi kesalahan: " + e.getMessage());
                errorAlert.showAndWait();
                e.printStackTrace();
            }
        });
        
        btnEdit.getStyleClass().add("icon-button");
        
        container.getChildren().addAll(cmbStatus, btnEdit);
        return container;
    }

    private Status getStatusFromDisplayText(String displayText) {
        if (displayText == null) return null;
        
        switch (displayText) {
            case "Menunggu Kurir":
                return Status.Menunggu_Kurir;
            case "Dikirim":
                return Status.Dikirim;
            case "Tiba di Tujuan":
                return Status.Tiba_Di_Tujuan;
            case "Gagal":
                return Status.Gagal;
            default:
                return null;
        }
    }

    private List<Status> getValidNextStatuses(Status currentStatus) {
        if (!SUPPORTED_STATUSES.contains(currentStatus)) {
            return Collections.emptyList();
        }
        
        switch (currentStatus) {
            case Menunggu_Kurir:
                return Collections.singletonList(Status.Dikirim);
            case Dikirim:
                return Arrays.asList(Status.Tiba_Di_Tujuan, Status.Gagal);
            case Tiba_Di_Tujuan:
            case Gagal:
                return Collections.emptyList(); 
            default:
                return Collections.emptyList();
        }
    }
    
    public void cleanup() {
        if (notificationService != null && !notificationService.isShutdown()) {
            notificationService.shutdown();
            System.out.println("Notification service cleanup berhasil!");
        }
    }
}