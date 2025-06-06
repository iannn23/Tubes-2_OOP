package com.labpro.controller;

import com.labpro.model.Kurir;
import com.labpro.model.Pengiriman;
import com.labpro.model.Status;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.fasterxml.jackson.core.type.TypeReference;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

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

    private Kurir currentCourier;
    private PengirimanRepository pengirimanRepo;

    private ObservableList<Pengiriman> allShipments = FXCollections.observableArrayList();
    private static final int PAGE_SIZE = 5;
    private int currentPage = 0;

    // Define the 4 supported statuses
    private static final List<Status> SUPPORTED_STATUSES = Arrays.asList(
        Status.Menunggu_Kurir,
        Status.Dikirim,
        Status.Tiba_Di_Tujuan,
        Status.Gagal
    );

    public void setCurrentCourier(Kurir kurir) {
        this.currentCourier = kurir;
        updateKurirInfo();
        loadShipments(0);
        updateStatistics();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        DataAdapter<List<Pengiriman>> adapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        pengirimanRepo = new PengirimanRepository(adapter);

        setupButtonHandlers();
        setupPaginationHandlers();
    }

    private void setupButtonHandlers() {
        if (btnRefresh != null) {
            btnRefresh.setOnAction(e -> refreshData());
        }
        if (btnLaporan != null) {
            btnLaporan.setOnAction(e -> generateReport());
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

    private void refreshData() {
        if (currentCourier != null) {
            loadShipments(currentPage);
            updateStatistics();
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Refresh");
            alert.setHeaderText("Data Berhasil Direfresh");
            alert.setContentText("Data pengiriman telah diperbarui.");
            alert.showAndWait();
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
            
            // Only count the 4 supported statuses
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
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Gagal Membuat Laporan");
            alert.setContentText("Terjadi kesalahan: " + e.getMessage());
            alert.showAndWait();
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
        
        // Only count the 4 supported statuses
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

    // Helper method to get shipments with only supported statuses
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

        // Use filtered shipments (only 4 supported statuses)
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

    // Method untuk mengkonversi status ke display text (hanya 4 status)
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

    // Method untuk mengkonversi display text kembali ke Status (hanya 4 status)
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
                return "#F44336"; // Red color for failed status
            default:
                return "#666666"; 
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

        // Display user-friendly status text (only for supported statuses)
        String statusText = getStatusDisplayText(p.getStatus());
        Label status = createStatusLabel(statusText);
        status.setWrapText(true);

        HBox actionContainer = createActionButtons(p);
        actionContainer.setPrefWidth(200);

        box.getChildren().addAll(noResi, penerima, alamat, status, actionContainer);
        return box;
    }

    private HBox createActionButtons(Pengiriman p) {
        HBox container = new HBox(10);
        container.setStyle("-fx-alignment: center;");
    
        ComboBox<String> cmbStatus = new ComboBox<>();
        cmbStatus.setPrefWidth(120);
        
        Status currentStatus = p.getStatus();
        
        // Only proceed if current status is supported
        if (!SUPPORTED_STATUSES.contains(currentStatus)) {
            Label invalidLabel = new Label("Status Tidak Valid");
            invalidLabel.setStyle("-fx-text-fill: red;");
            container.getChildren().add(invalidLabel);
            return container;
        }
        
        List<Status> validNext = getValidNextStatuses(currentStatus);
        
        cmbStatus.getItems().clear();
        // Add current status with user-friendly display text
        cmbStatus.getItems().add(getStatusDisplayText(currentStatus));
        // Add valid next statuses with user-friendly display text
        for (Status status : validNext) {
            cmbStatus.getItems().add(getStatusDisplayText(status));
        }
        cmbStatus.setValue(getStatusDisplayText(currentStatus));
    
        // Create button sama seperti di PengirimanController
        ImageView iconEdit = new ImageView(new Image(getClass().getResource("/image/Edit.png").toExternalForm()));
        iconEdit.setFitHeight(20);
        iconEdit.setFitWidth(20);
        Button btnEdit = new Button("", iconEdit);
        btnEdit.setOnAction(event -> {
            try {
                String selectedDisplayText = cmbStatus.getValue();
                Status newStatus = getStatusFromDisplayText(selectedDisplayText);
                
                if (newStatus != null && !newStatus.equals(currentStatus)) {
                    // Update the pengiriman object
                    p.setStatus(newStatus);
                    p.setTanggalDiperbarui(LocalDateTime.now());
                    
                    // Save to repository using the correct method
                    pengirimanRepo.update(p);  // or pengirimanRepo.update(p); depending on your repository
                    
                    // Show success message
                    Alert alert = new Alert(Alert.AlertType.INFORMATION);
                    alert.setTitle("Berhasil");
                    alert.setHeaderText("Status Berhasil Diperbarui");
                    alert.setContentText("Status pengiriman berhasil diubah menjadi: " + selectedDisplayText);
                    alert.showAndWait();
                    
                    // Refresh the page to show updated data
                    loadShipments(currentPage);
                    updateStatistics(); // Changed from updateStatusCounts() to updateStatistics()
                    
                }
            } catch (Exception e) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText("Terjadi Kesalahan");
                alert.setContentText("Error: " + e.getMessage());
                alert.showAndWait();
                e.printStackTrace();
            }
        });
        
        // Gunakan styleClass yang sama seperti di PengirimanController
        btnEdit.getStyleClass().add("icon-button");
        
        container.getChildren().addAll(cmbStatus, btnEdit);
        return container;
    }

    // Method untuk mendapatkan status selanjutnya yang valid (hanya 4 status)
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
                return Collections.emptyList(); // Final states
            default:
                return Collections.emptyList();
        }
    }
}