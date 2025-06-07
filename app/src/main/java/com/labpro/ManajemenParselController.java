package com.labpro;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.geometry.Insets;
import javafx.geometry.Pos;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.ParselRepository;
import com.labpro.model.Parsel;
import com.labpro.utils.ParselStatusHelper;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.stream.Collectors;
import javafx.scene.image.ImageView;

public class ManajemenParselController implements Initializable {

    // Komponen FXML 
    @FXML private TextField fieldPencarian;
    @FXML private Button SearchButton;
    @FXML private ComboBox<String> comboFilterStatus; 
    @FXML private ComboBox<String> comboFilterJenisBarang;
    @FXML private Button tombolTambahParsel;
    @FXML private VBox parselContainer;
    @FXML private Button prevButton;
    @FXML private Button nextButton;


    // Data dan Repository
    private ParselRepository parselRepository;
    private ObservableList<Parsel> daftarParsel = FXCollections.observableArrayList();
    
    // Pagination variable
    private ObservableList<Parsel> allFilteredData = FXCollections.observableArrayList();
    private int currentPage = 1;
    private int itemsPerPage = 5; 
    private int totalPages = 1;
    
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        inisialisasiRepository();
        setupStatusComboBox();
        setupFilter();
        setupPagination(); 
        muatData();
        setupEventHandlers();
    }

    private void inisialisasiRepository() {
        try {
            DataAdapter<List<Parsel>> adapter = new JSONAdapter<>(new TypeReference<List<Parsel>>() {});
            parselRepository = new ParselRepository(adapter);
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal inisialisasi: " + e.getMessage());
        }
    }

    private void setupStatusComboBox() {
        comboFilterStatus.getItems().setAll(
            "Semua Status",
            "Belum Terdaftar",
            "Terdaftar"
        );
        comboFilterStatus.setValue("Semua Status");
        comboFilterStatus.setOnAction(e -> {
            updateFilterJenisBarang(); 
            filterData();
        });
    }
    // Setup untuk pagination 
    private void setupPagination() {
        updatePaginationButtons();
    }

    private void updatePaginationButtons() {
        prevButton.setDisable(currentPage <= 1);
        nextButton.setDisable(currentPage >= totalPages);
        
        prevButton.setOnAction(e -> goToPage(currentPage - 1));
        nextButton.setOnAction(e -> goToPage(currentPage + 1));
    }

    private void goToPage(int page) {
        if (page < 1 || page > totalPages) {
            return;
        }
        
        currentPage = page;
        updateTableForCurrentPage();
        updatePaginationButtons();
    }

    private void updateTableForCurrentPage() {
        int startIndex = (currentPage - 1) * itemsPerPage;
        int endIndex = Math.min(startIndex + itemsPerPage, allFilteredData.size());
        
        List<Parsel> pageData = allFilteredData.subList(startIndex, endIndex);
        displayParselCards(pageData);
    }

    // Display parsel 
    private void displayParselCards(List<Parsel> parselList) {
        parselContainer.getChildren().clear();
        
        for (Parsel parsel : parselList) {
            HBox card = createParselCard(parsel);
            parselContainer.getChildren().add(card);
        }
    }

    private HBox createParselCard(Parsel parsel) {
        HBox card = new HBox();
        card.setPrefHeight(36);
        card.setAlignment(Pos.CENTER_LEFT);
        card.setSpacing(10);
        card.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 0 0 8 8; -fx-border-color: #e5e7eb; -fx-border-width: 0 1 1 1;");
        
        // ID Parsel
        Label idLabel = new Label(parsel.getId());
        idLabel.setPrefWidth(131);
        idLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: #374151;");
        idLabel.setPadding(new Insets(0, 0, 0, 20));
        
        // Dimensi
        Label dimensiLabel = new Label(parsel.getDimensiFormatted());
        dimensiLabel.setPrefWidth(150);
        dimensiLabel.setStyle("-fx-text-fill: #6b7280;");
        
        // Berat
        Label beratLabel = new Label(parsel.getBeratGram() + " gram");
        beratLabel.setPrefWidth(114);
        beratLabel.setStyle("-fx-text-fill: #6b7280;");
        
        // Jenis Barang
        Label jenisLabel = new Label(parsel.getJenisBarang());
        jenisLabel.setPrefWidth(120);
        jenisLabel.setStyle("-fx-text-fill: #6b7280;");
        
        // Status
        Label statusLabel = new Label(ParselStatusHelper.getStatusDisplay(parsel.getStatus()));
        statusLabel.setPrefWidth(128);
        statusLabel.setStyle("-fx-text-fill: #6b7280;");
        
        // Action buttons
        HBox actionBox = new HBox(8);
        actionBox.setAlignment(Pos.CENTER_LEFT);
        actionBox.setPrefWidth(180);
        
        // View button 
        Button viewBtn = new Button();
        viewBtn.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/view.png"), 20, 20, true, true)));
        viewBtn.getStyleClass().add("icon-button");
        viewBtn.setTooltip(new Tooltip("Lihat Detail"));
        viewBtn.setOnAction(e -> tampilkanDetail(parsel));
        
        // Edit button (hanya untuk "Belum Terdaftar")
        Button editBtn = new Button();
        editBtn.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/edit.png"), 20, 20, true, true)));
        editBtn.getStyleClass().add("icon-button");
        editBtn.setTooltip(new Tooltip("Edit Parsel"));
        editBtn.setDisable(!ParselStatusHelper.bisaDiedit(parsel.getStatus()));
        editBtn.setOnAction(e -> {
            if (ParselStatusHelper.bisaDiedit(parsel.getStatus())) {
                editParsel(parsel);
            } else {
                tampilkanAlert(Alert.AlertType.WARNING, "Tidak Bisa Hapus", 
            "Hanya parsel dengan status 'Belum Terdaftar' yang bisa dihapus!");
            }
        });
        
        // Delete button (hanya untuk status "Belum Terdaftar") 
        Button deleteBtn = new Button();
        deleteBtn.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/bin.png"), 20, 20, true, true)));
        deleteBtn.getStyleClass().add("icon-button");
        deleteBtn.setTooltip(new Tooltip("Hapus Parsel"));
        deleteBtn.setDisable(!ParselStatusHelper.bisaDihapus(parsel.getStatus()));
        deleteBtn.setOnAction(e -> {
            if (ParselStatusHelper.bisaDihapus(parsel.getStatus())) {
                hapusParsel(parsel);
            } else {
                tampilkanAlert(Alert.AlertType.WARNING, "Tidak Bisa Hapus", 
            "Hanya parsel dengan status 'Belum Terdaftar' yang bisa dihapus!");
            }
        });
        
        actionBox.getChildren().addAll(viewBtn, editBtn, deleteBtn);
        
        card.getChildren().addAll(idLabel, dimensiLabel, beratLabel, jenisLabel, statusLabel, actionBox);
        
        return card;
    }

    // Filter setup
   private void setupFilter() {
        comboFilterJenisBarang.getItems().add("Semua Jenis");
        comboFilterJenisBarang.setValue("Semua Jenis");

        fieldPencarian.textProperty().addListener((obs, old, newVal) -> filterData());
        comboFilterJenisBarang.setOnAction(e -> filterData());
        comboFilterStatus.setOnAction(e -> filterData());
    }
    private void setupEventHandlers() {
        tombolTambahParsel.setOnAction(e -> tambahParsel());
        SearchButton.setOnAction(e -> filterData());
    }

    private void muatData() {
         try {
            List<Parsel> semua = parselRepository.findAll();
            daftarParsel.clear();
            daftarParsel.addAll(semua);
            updateFilterJenisBarang();
            filterData();
        } catch (Exception e) {
            tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal memuat data: " + e.getMessage());
        }
    }

    private void updateFilterJenisBarang() {
        String selectedStatus = comboFilterStatus.getValue();
        List<Parsel> filteredByStatus = daftarParsel;
        if (!"Semua Status".equals(selectedStatus)) {
            filteredByStatus = daftarParsel.stream()
                .filter(p -> ParselStatusHelper.getStatusDisplay(p.getStatus()).equals(selectedStatus))
                .collect(Collectors.toList());
        }
        List<String> jenisUnik = filteredByStatus.stream()
            .map(Parsel::getJenisBarang)
            .distinct()
            .sorted()
            .collect(Collectors.toList());

        String selected = comboFilterJenisBarang.getValue();
        comboFilterJenisBarang.getItems().clear();
        comboFilterJenisBarang.getItems().add("Semua Jenis");
        comboFilterJenisBarang.getItems().addAll(jenisUnik);
        if (selected != null && comboFilterJenisBarang.getItems().contains(selected)) {
            comboFilterJenisBarang.setValue(selected);
        } else {
            comboFilterJenisBarang.setValue("Semua Jenis");
        }
    }

    // Filter data
     private void filterData() {
        String pencarian = fieldPencarian.getText().toLowerCase();
        String filterJenis = comboFilterJenisBarang.getValue();
        String selectedStatus = comboFilterStatus.getValue();

        // Filter untuk pencarian
        List<Parsel> hasil = daftarParsel.stream()
            .filter(p -> pencarian.isEmpty() ||
                p.getId().toLowerCase().contains(pencarian) ||
                p.getJenisBarang().toLowerCase().contains(pencarian) ||
                p.getDimensiFormatted().toLowerCase().contains(pencarian))
            .collect(Collectors.toList());

        // Filter status
        if (!"Semua Status".equals(selectedStatus)) {
            hasil = hasil.stream()
                .filter(p -> ParselStatusHelper.getStatusDisplay(p.getStatus()).equals(selectedStatus))
                .collect(Collectors.toList());
        }

        // Filter jenis barang
        if (!"Semua Jenis".equals(filterJenis)) {
            hasil = hasil.stream()
                .filter(p -> filterJenis.equals(p.getJenisBarang()))
                .collect(Collectors.toList());
        }

        allFilteredData.clear();
        allFilteredData.addAll(hasil);

        totalPages = (int) Math.ceil((double) allFilteredData.size() / itemsPerPage);
        currentPage = 1;

        updateTableForCurrentPage();
        Platform.runLater(this::updatePaginationButtons);
    }

    // Untuk nambah parsel
    private void tambahParsel() {
        Dialog<Parsel> dialog = buatDialog("Tambah Parsel", null);
        Optional<Parsel> result = dialog.showAndWait();
        
        result.ifPresent(parsel -> {
            try {
                if (parselRepository.findById(parsel.getId()) != null) {
                    tampilkanAlert(Alert.AlertType.WARNING, "Error", "ID sudah digunakan!");
                    return;
                }
                parselRepository.save(parsel);
                muatData();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Parsel berhasil ditambahkan!");
            } catch (Exception e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal menambah: " + e.getMessage());
            }
        });
    }

    // Untuk edit parsel
    private void editParsel(Parsel parsel) {
        if (!ParselStatusHelper.bisaDiedit(parsel.getStatus())) {
            tampilkanAlert(Alert.AlertType.WARNING, "Error", 
                "Hanya parsel dengan status 'Belum Terdaftar' yang bisa diedit!");
            return;
        }

        Dialog<Parsel> dialog = buatDialog("Edit Parsel", parsel);
        Optional<Parsel> result = dialog.showAndWait();
        
        result.ifPresent(updated -> {
            try {
                parselRepository.update(updated);
                muatData();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Parsel berhasil diperbarui!");
            } catch (Exception e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal update: " + e.getMessage());
            }
        });
    }

    // Untuk hapus parsel
    private void hapusParsel(Parsel parsel) {
        if (!ParselStatusHelper.bisaDihapus(parsel.getStatus())) {
            tampilkanAlert(Alert.AlertType.WARNING, "Error", 
                "Hanya parsel dengan status 'Belum Terdaftar' yang bisa dihapus!");
            return;
        }

        Dialog<ButtonType> konfirmasi = new Dialog<>();
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.getDialogPane().getStylesheets().add(getClass().getResource("/css/parsel-styles.css").toExternalForm());
        konfirmasi.getDialogPane().getStyleClass().add("confirmation-dialog");

        ButtonType btnHapus = new ButtonType("Hapus", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        konfirmasi.getDialogPane().getButtonTypes().addAll(btnHapus, btnBatal);

        Button deleteButton = (Button) konfirmasi.getDialogPane().lookupButton(btnHapus);
        Button cancelButton = (Button) konfirmasi.getDialogPane().lookupButton(btnBatal);
        deleteButton.getStyleClass().addAll("danger-button");
        cancelButton.getStyleClass().addAll("safe-button");

        VBox mainContainer = new VBox();
        mainContainer.setSpacing(0);

        // Header
        VBox headerSection = new VBox();
        headerSection.getStyleClass().add("confirmation-header");
        
        Label titleLabel = new Label("Hapus Parsel");
        titleLabel.getStyleClass().add("confirmation-title");
        headerSection.getChildren().add(titleLabel);

        // Content
        VBox contentSection = new VBox();
        contentSection.getStyleClass().add("confirmation-content");

        Label messageLabel = new Label("Apakah Anda yakin ingin menghapus parsel '" + parsel.getId() + "'?");
        messageLabel.getStyleClass().add("confirmation-message");

        Label warningLabel = new Label("Tindakan ini tidak akan dapat dibatalkan.");
        warningLabel.getStyleClass().add("confirmation-warning");

        contentSection.getChildren().addAll(messageLabel, warningLabel);

        mainContainer.getChildren().addAll(headerSection, contentSection);
        konfirmasi.getDialogPane().setContent(mainContainer);

        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) == btnHapus) {
            try {
                parselRepository.delete(parsel.getId());
                muatData();
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Parsel berhasil dihapus!");
            } catch (Exception e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal hapus: " + e.getMessage());
            }
        }
    }

    private Dialog<Parsel> buatDialog(String judul, Parsel existing) {
        Dialog<Parsel> dialog = new Dialog<>();
        dialog.setTitle(judul);
        
        // Setup dialog 
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/parsel-styles.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        ButtonType btnBatal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, btnBatal);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(btnSimpan);
        Button cancelButton = (Button) dialog.getDialogPane().lookupButton(btnBatal);
        saveButton.getStyleClass().addAll("button-primary", "dialog-button");
        cancelButton.getStyleClass().addAll("button-secondary", "dialog-button");

        TextField fieldId = new TextField();
        TextField fieldPanjang = new TextField();
        TextField fieldLebar = new TextField();
        TextField fieldTinggi = new TextField();
        TextField fieldBerat = new TextField();
        TextField fieldJenis = new TextField();

        // Style text fields
        fieldId.getStyleClass().add("styled-text-field");
        fieldPanjang.getStyleClass().add("styled-text-field");
        fieldLebar.getStyleClass().add("styled-text-field");
        fieldTinggi.getStyleClass().add("styled-text-field");
        fieldBerat.getStyleClass().add("styled-text-field");
        fieldJenis.getStyleClass().add("styled-text-field");

        // Prompt
        fieldId.setPromptText("Masukkan ID unik parsel");
        fieldPanjang.setPromptText("cm");
        fieldLebar.setPromptText("cm");
        fieldTinggi.setPromptText("cm");
        fieldBerat.setPromptText("gram");
        fieldJenis.setPromptText("Contoh: Elektronik, Pakaian, dll");

        if (existing != null) {
            fieldId.setText(existing.getId());
            fieldId.setDisable(true);
            fieldPanjang.setText(String.valueOf(existing.getPanjangCm()));
            fieldLebar.setText(String.valueOf(existing.getLebarCm()));
            fieldTinggi.setText(String.valueOf(existing.getTinggiCm()));
            fieldBerat.setText(String.valueOf(existing.getBeratGram()));
            fieldJenis.setText(existing.getJenisBarang());
        }

        VBox mainContainer = new VBox();
        mainContainer.getStyleClass().add("dialog-container");
        mainContainer.setSpacing(20);
        mainContainer.setPadding(new Insets(25));

        // Header section
        VBox headerSection = new VBox(10);
        headerSection.getStyleClass().add("dialog-header");
        
        Label titleLabel = new Label(judul);
        titleLabel.getStyleClass().add("dialog-title");
        
        Label subtitleLabel = new Label(existing != null ? 
            "Perbarui informasi parsel dengan detail yang akurat" : 
            "Masukkan informasi parsel dengan detail yang lengkap dan akurat");
        subtitleLabel.getStyleClass().add("dialog-subtitle");
        
        headerSection.getChildren().addAll(titleLabel, subtitleLabel);

        VBox formSection = new VBox(15);
        formSection.getStyleClass().add("form-section");

        // ID Section
        VBox idSection = createFormGroup("ID Parsel", fieldId, 
            existing != null ? "ID tidak dapat diubah setelah dibuat" : "ID tidak boleh sama");

        // Dimensions section
        Label dimensiLabel = new Label("Dimensi Parsel");
        dimensiLabel.getStyleClass().add("form-label");
        
        GridPane dimensiGrid = new GridPane();
        dimensiGrid.setHgap(15);
        dimensiGrid.setVgap(10);
        dimensiGrid.getStyleClass().add("dimension-grid");

        // Panjang
        VBox panjangBox = createDimensionField("Panjang", fieldPanjang);
        // Lebar  
        VBox lebarBox = createDimensionField("Lebar", fieldLebar);
        // Tinggi
        VBox tinggiBox = createDimensionField("Tinggi", fieldTinggi);

        dimensiGrid.add(panjangBox, 0, 0);
        dimensiGrid.add(lebarBox, 1, 0);
        dimensiGrid.add(tinggiBox, 2, 0);

        for (int i = 0; i < 3; i++) {
            dimensiGrid.getColumnConstraints().add(new javafx.scene.layout.ColumnConstraints());
            dimensiGrid.getColumnConstraints().get(i).setHgrow(Priority.ALWAYS);
        }

        VBox dimensiSection = new VBox(8);
        dimensiSection.getChildren().addAll(dimensiLabel, dimensiGrid);

        // Section berat
        VBox beratSection = createFormGroup("Berat Parsel", fieldBerat, "Berat dalam satuan gram (1-50000 gram)");

        // Section jenis
        VBox jenisSection = createFormGroup("Jenis Barang", fieldJenis, "Kategorikan jenis barang yang akan dikirim");

        // Info box
        HBox infoBox = new HBox(10);
        infoBox.getStyleClass().add("info-box");
        infoBox.setAlignment(Pos.CENTER_LEFT);
        
        Label infoText = new Label("Pastikan semua informasi Anda sudah benar");
        infoText.getStyleClass().add("info-text");
        infoBox.getChildren().add(infoText);

        formSection.getChildren().addAll(
            idSection,
            dimensiSection, 
            beratSection,
            jenisSection,
            infoBox
        );

        mainContainer.getChildren().addAll(headerSection, formSection);

        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("dialog-scroll");
        scrollPane.setPrefSize(500, 600);

        dialog.getDialogPane().setContent(scrollPane);

        dialog.setResultConverter(button -> {
            if (button == btnSimpan) {
                try {
                    String id = fieldId.getText().trim();
                    int panjang = Integer.parseInt(fieldPanjang.getText().trim());
                    int lebar = Integer.parseInt(fieldLebar.getText().trim());
                    int tinggi = Integer.parseInt(fieldTinggi.getText().trim());
                    int berat = Integer.parseInt(fieldBerat.getText().trim());
                    String jenis = fieldJenis.getText().trim();

                    if (id.isEmpty() || jenis.isEmpty()) {
                        tampilkanAlert(Alert.AlertType.WARNING, "Error", "Semua field harus diisi!");
                        return null;
                    }

                    if (existing != null) {
                        existing.setPanjangCm(panjang);
                        existing.setLebarCm(lebar);
                        existing.setTinggiCm(tinggi);
                        existing.setBeratGram(berat);
                        existing.setJenisBarang(jenis);
                        return existing;
                    } else {
                        Parsel newParsel = new Parsel(id, panjang, lebar, tinggi, berat, jenis);
                        // Set status default untuk parsel baru sebagai belum terdaftar
                        newParsel.setStatus(ParselStatusHelper.STATUS_NOT_REGISTERED);
                        return newParsel;
                    }
                } catch (NumberFormatException e) {
                    tampilkanAlert(Alert.AlertType.ERROR, "Error", "Format angka tidak valid!");
                    return null;
                }
            }
            return null;
        });

        return dialog;
    }

    private VBox createFormGroup(String labelText, TextField field, String helpText) {
        VBox group = new VBox(8);
        group.getStyleClass().add("form-group");

        Label label = new Label(labelText);
        label.getStyleClass().add("form-label");

        if (helpText != null && !helpText.isEmpty()) {
            Label help = new Label(helpText);
            help.getStyleClass().add("form-help-text");
            group.getChildren().addAll(label, field, help);
        } else {
            group.getChildren().addAll(label, field);
        }

        return group;
    }

    private VBox createDimensionField(String labelText, TextField field) {
        VBox container = new VBox(5);
        
        Label label = new Label(labelText);
        label.getStyleClass().add("dimension-label");
        
        field.getStyleClass().add("dimension-field");
        field.setPrefWidth(80);
        
        container.getChildren().addAll(label, field);
        return container;
    }

    // Untuk menunjukan detail informasi parsel ke pengguna
    private void tampilkanDetail(Parsel parsel) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Detail Parsel");
        dialog.getDialogPane().getStylesheets().add(getClass().getResource("/css/parsel-styles.css").toExternalForm());
        dialog.getDialogPane().getStyleClass().add("dialog-pane");

        ButtonType closeButton = new ButtonType("Tutup", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        Button closeBtn = (Button) dialog.getDialogPane().lookupButton(closeButton);
        closeBtn.getStyleClass().addAll("button-primary", "dialog-button");

        // Main container
        VBox mainContainer = new VBox();
        mainContainer.getStyleClass().add("detail-container");
        mainContainer.setSpacing(20);
        mainContainer.setPadding(new Insets(25));

        // Header
        VBox headerSection = new VBox(10);
        headerSection.getStyleClass().add("detail-header");
        
        Label titleLabel = new Label("Informasi Parsel");
        titleLabel.getStyleClass().add("detail-title");
        
        Label idLabel = new Label(parsel.getId());
        idLabel.getStyleClass().add("detail-id");
        
        headerSection.getChildren().addAll(titleLabel, idLabel);

        // Info cards container
        VBox cardsContainer = new VBox(15);
        cardsContainer.getStyleClass().add("detail-cards");

        VBox basicCard = createDetailCard("Informasi Dasar", 
            new String[]{"ID Parsel", "Jenis Barang", "Status"},
            new String[]{parsel.getId(), parsel.getJenisBarang(), 
                        ParselStatusHelper.getStatusDisplay(parsel.getStatus())});

        VBox dimensionsCard = createDetailCard("Dimensi & Berat",
            new String[]{"Panjang", "Lebar", "Tinggi", "Berat", "Volume"},
            new String[]{parsel.getPanjangCm() + " cm", parsel.getLebarCm() + " cm", 
                        parsel.getTinggiCm() + " cm", parsel.getBeratGram() + " gram",
                        String.format("%.2f cm3", (double) parsel.getPanjangCm() * parsel.getLebarCm() * parsel.getTinggiCm())});

        // Status card
        VBox statusCard = createStatusCard(parsel);

        cardsContainer.getChildren().addAll(basicCard, dimensionsCard, statusCard);

        mainContainer.getChildren().addAll(headerSection, cardsContainer);

        ScrollPane scrollPane = new ScrollPane(mainContainer);
        scrollPane.setFitToWidth(true);
        scrollPane.getStyleClass().add("detail-scroll");
        scrollPane.setPrefSize(450, 500);

        dialog.getDialogPane().setContent(scrollPane);
        dialog.showAndWait();
    }

    private VBox createDetailCard(String title, String[] labels, String[] values) {
        VBox card = new VBox(15);
        card.getStyleClass().add("detail-card");

        Label cardTitle = new Label(title);
        cardTitle.getStyleClass().add("card-title");

        VBox content = new VBox(10);
        content.getStyleClass().add("card-content");

        for (int i = 0; i < labels.length && i < values.length; i++) {
            HBox row = new HBox();
            row.getStyleClass().add("detail-row");
            row.setAlignment(Pos.CENTER_LEFT);

            Label label = new Label(labels[i]);
            label.getStyleClass().add("detail-label");
            label.setMinWidth(100);

            Label value = new Label(values[i]);
            value.getStyleClass().add("detail-value");

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);

            row.getChildren().addAll(label, spacer, value);
            content.getChildren().add(row);
        }

        card.getChildren().addAll(cardTitle, content);
        return card;
    }

    private VBox createStatusCard(Parsel parsel) {
        VBox card = new VBox(15);
        card.getStyleClass().add("status-card");

        Label cardTitle = new Label("Status Parsel");
        cardTitle.getStyleClass().add("card-title");

        HBox statusContainer = new HBox(10);
        statusContainer.setAlignment(Pos.CENTER_LEFT);
        statusContainer.getStyleClass().add("status-container");

        Label statusLabel = new Label(ParselStatusHelper.getStatusDisplay(parsel.getStatus()));
        statusLabel.getStyleClass().addAll("status-badge", getStatusClass(parsel.getStatus()));

        String statusDescription = getStatusDescription(parsel.getStatus());
        Label descLabel = new Label(statusDescription);
        descLabel.getStyleClass().add("status-description");

        statusContainer.getChildren().add(statusLabel);

        VBox statusInfo = new VBox(5);
        statusInfo.getChildren().addAll(statusContainer, descLabel);

        card.getChildren().addAll(cardTitle, statusInfo);
        return card;
    }

    private String getStatusClass(String status) {
        switch (status.toLowerCase()) {
            case "not_registered":
            case "unregistered":
                return "status-default";
            case "registered":
                return "status-registered";
            default:
                return "status-default";
        }
    }

    private String getStatusDescription(String status) {
        switch (status.toLowerCase()) {
            case "not_registered":
                return "Parsel belum terdaftar dalam sistem";
            case "registered":
                return "Parsel telah terdaftar dan siap untuk diproses";
            default:
                return "Status tidak diketahui";
        }
    }

    private Alert createStyledAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        
        alert.getDialogPane().getStylesheets().add(getClass().getResource("/css/parsel-styles.css").toExternalForm());
        alert.getDialogPane().getStyleClass().add("alert-pane");
        
        alert.getDialogPane().getButtonTypes().forEach(buttonType -> {
            Button button = (Button) alert.getDialogPane().lookupButton(buttonType);
            if (buttonType.getButtonData() == ButtonBar.ButtonData.OK_DONE) {
                button.getStyleClass().add("button-primary");
            } else {
                button.getStyleClass().add("button-secondary");
            }
            button.getStyleClass().add("alert-button");
        });

        return alert;
    }

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = createStyledAlert(tipe, judul, null, pesan);
        alert.showAndWait();
    }

    public void refreshData() {
        muatData();
    }

    // Method untuk mendapatkan parsel yang tersedia untuk pengiriman
    public List<Parsel> getParselTersedia() {
        return daftarParsel.stream()
            .filter(p -> "registered".equalsIgnoreCase(p.getStatus()))
            .collect(Collectors.toList());
    }
}