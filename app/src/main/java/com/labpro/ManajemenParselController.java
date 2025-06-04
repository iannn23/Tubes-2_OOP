package com.labpro;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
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
    @FXML private TableView<Parsel> tabelParsel;
    @FXML private TableColumn<Parsel, String> kolomIdParsel;
    @FXML private TableColumn<Parsel, String> kolomDimensi;
    @FXML private TableColumn<Parsel, Integer> kolomBerat;
    @FXML private TableColumn<Parsel, String> kolomJenisBarang;
    @FXML private TableColumn<Parsel, String> kolomStatus;
    @FXML private TableColumn<Parsel, Void> kolomAksi;

    @FXML private TextField fieldPencarian;
    @FXML private ComboBox<String> comboFilterStatus;
    @FXML private ComboBox<String> comboFilterJenisBarang;
    @FXML private Button tombolTambahParsel;
    @FXML private Button tombolRefresh;

    // Data dan Repository
    private ParselRepository parselRepository;
    private ObservableList<Parsel> daftarParsel = FXCollections.observableArrayList();
    private ObservableList<Parsel> daftarParselTerfilter = FXCollections.observableArrayList();

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        inisialisasiRepository();
        setupTabel();
        setupFilter();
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

    private void setupTabel() {
        kolomIdParsel.setCellValueFactory(new PropertyValueFactory<>("id"));
        kolomDimensi.setCellValueFactory(cellData -> 
            new SimpleStringProperty(cellData.getValue().getDimensiFormatted()));
        kolomBerat.setCellValueFactory(new PropertyValueFactory<>("beratGram"));
        kolomJenisBarang.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));
        kolomStatus.setCellValueFactory(cellData -> 
            new SimpleStringProperty(ParselStatusHelper.getStatusDisplay(cellData.getValue().getStatus())));

        setupKolomAksi();
        tabelParsel.setItems(daftarParselTerfilter);

        // Double click untuk detail
        tabelParsel.setRowFactory(tv -> {
            TableRow<Parsel> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    tampilkanDetail(row.getItem());
                }
            });
            return row;
        });
    }

     // Setup untuk bagian kolom aksi
    private void setupKolomAksi() {
        kolomAksi.setCellFactory(param -> new TableCell<Parsel, Void>() {
            private final Button btnEdit = new Button();
            private final Button btnHapus = new Button();
            private final Button btnDetail = new Button();
            private final HBox box = new HBox(8);

            {
                // Setting tampilan button edit, hapus dan detail
                btnEdit.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/edit.png"), 20, 20, true, true)));
                btnHapus.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/bin.png"), 20, 20, true, true)));
                btnDetail.setGraphic(new ImageView(new Image(getClass().getResourceAsStream("/image/view.png"), 20, 20, true, true)));

                btnEdit.getStyleClass().add("button-edit");
                btnHapus.getStyleClass().add("button-hapus");
                btnDetail.getStyleClass().add("button-detail");

                btnDetail.setTooltip(new Tooltip("Lihat Detail"));
                btnEdit.setTooltip(new Tooltip("Edit Parsel"));
                btnHapus.setTooltip(new Tooltip("Hapus Parsel"));

                box.setAlignment(Pos.CENTER);
                box.getChildren().addAll(btnDetail, btnEdit, btnHapus);

                btnEdit.setOnAction(e -> {
                    Parsel parsel = getTableView().getItems().get(getIndex());
                    if (ParselStatusHelper.bisaDiedit(parsel.getStatus())) {
                        editParsel(parsel);
                    } else {
                        tampilkanAlert(Alert.AlertType.WARNING, "Tidak Bisa Edit", 
                            "Hanya parsel dengan status 'Terdaftar' yang bisa diedit!");
                    }
                });

                btnHapus.setOnAction(e -> {
                    Parsel parsel = getTableView().getItems().get(getIndex());
                    if (ParselStatusHelper.bisaDihapus(parsel.getStatus())) {
                        hapusParsel(parsel);
                    } else {
                        tampilkanAlert(Alert.AlertType.WARNING, "Tidak Bisa Hapus", 
                            "Hanya parsel dengan status 'Terdaftar' yang bisa dihapus!");
                    }
                });
                btnDetail.setOnAction(e -> tampilkanDetail(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    if (getIndex() < getTableView().getItems().size()) {
                        Parsel parsel = getTableView().getItems().get(getIndex());
                        boolean bisaEdit = ParselStatusHelper.bisaDiedit(parsel.getStatus());
                        boolean bisaHapus = ParselStatusHelper.bisaDihapus(parsel.getStatus());

                        btnEdit.setDisable(!bisaEdit);
                        btnHapus.setDisable(!bisaHapus);

                        if (!bisaEdit) {
                            btnEdit.setTooltip(new Tooltip("Hanya parsel 'Terdaftar' yang bisa diedit"));
                        }
                        if (!bisaHapus) {
                            btnHapus.setTooltip(new Tooltip("Hanya parsel 'Terdaftar' yang bisa dihapus"));
                        }
                    }
                    setGraphic(box);
                }
            }
        });
    }

    // Bagian filter setup
    private void setupFilter() {
        comboFilterStatus.getItems().addAll(ParselStatusHelper.getAllStatusForFilter());
        comboFilterStatus.setValue("Semua Status");
        
        comboFilterJenisBarang.getItems().add("Semua Jenis");
        comboFilterJenisBarang.setValue("Semua Jenis");

        fieldPencarian.textProperty().addListener((obs, old, newVal) -> filterData());
        comboFilterStatus.setOnAction(e -> filterData());
        comboFilterJenisBarang.setOnAction(e -> filterData());
    }

    private void setupEventHandlers() {
        tombolTambahParsel.setOnAction(e -> tambahParsel());
        tombolRefresh.setOnAction(e -> {
            muatData();
            tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Data berhasil diperbarui");
        });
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
        List<String> jenisUnik = daftarParsel.stream()
            .map(Parsel::getJenisBarang)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        
        String selected = comboFilterJenisBarang.getValue();
        comboFilterJenisBarang.getItems().clear();
        comboFilterJenisBarang.getItems().add("Semua Jenis");
        comboFilterJenisBarang.getItems().addAll(jenisUnik);
        comboFilterJenisBarang.setValue(jenisUnik.contains(selected) ? selected : "Semua Jenis");
    }

    private void filterData() {
        String pencarian = fieldPencarian.getText().toLowerCase();
        String filterStatus = comboFilterStatus.getValue();
        String filterJenis = comboFilterJenisBarang.getValue();

        List<Parsel> hasil = daftarParsel.stream()
            .filter(p -> pencarian.isEmpty() || 
                p.getId().toLowerCase().contains(pencarian) ||
                p.getJenisBarang().toLowerCase().contains(pencarian))
            .filter(p -> "Semua Status".equals(filterStatus) || 
                ParselStatusHelper.getStatusDisplay(p.getStatus()).equals(filterStatus))
            .filter(p -> "Semua Jenis".equals(filterJenis) || p.getJenisBarang().equals(filterJenis))
            .collect(Collectors.toList());

        daftarParselTerfilter.clear();
        daftarParselTerfilter.addAll(hasil);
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
                tampilkanAlert(Alert.AlertType.INFORMATION, "Sukses", "Parsel berhasil ditambah!");
            } catch (Exception e) {
                tampilkanAlert(Alert.AlertType.ERROR, "Error", "Gagal menambah: " + e.getMessage());
            }
        });
    }

    // Untuk edit parsel
    private void editParsel(Parsel parsel) {
        if (!ParselStatusHelper.bisaDiedit(parsel.getStatus())) {
            tampilkanAlert(Alert.AlertType.WARNING, "Error", 
                "Hanya parsel dengan status 'Terdaftar' yang bisa diedit!");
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
                "Hanya parsel dengan status 'Terdaftar' yang bisa dihapus!");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi");
        konfirmasi.setHeaderText("Hapus Parsel");
        konfirmasi.setContentText("Yakin hapus parsel '" + parsel.getId() + "'?");

        if (konfirmasi.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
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
        dialog.setHeaderText("Masukkan data parsel:");

        ButtonType btnSimpan = new ButtonType("Simpan", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnSimpan, ButtonType.CANCEL);

        TextField fieldId = new TextField();
        TextField fieldPanjang = new TextField();
        TextField fieldLebar = new TextField();
        TextField fieldTinggi = new TextField();
        TextField fieldBerat = new TextField();
        TextField fieldJenis = new TextField();

        if (existing != null) {
            fieldId.setText(existing.getId());
            fieldId.setDisable(true);
            fieldPanjang.setText(String.valueOf(existing.getPanjangCm()));
            fieldLebar.setText(String.valueOf(existing.getLebarCm()));
            fieldTinggi.setText(String.valueOf(existing.getTinggiCm()));
            fieldBerat.setText(String.valueOf(existing.getBeratGram()));
            fieldJenis.setText(existing.getJenisBarang());
        }

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        content.getChildren().addAll(
            new Label("ID Parsel:"), fieldId,
            new Label("Panjang (cm):"), fieldPanjang,
            new Label("Lebar (cm):"), fieldLebar,
            new Label("Tinggi (cm):"), fieldTinggi,
            new Label("Berat (gram):"), fieldBerat,
            new Label("Jenis Barang:"), fieldJenis
        );

        dialog.getDialogPane().setContent(content);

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
                        return new Parsel(id, panjang, lebar, tinggi, berat, jenis);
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

    // Untuk menunjukan detail informasi parsel ke pengguna
    private void tampilkanDetail(Parsel parsel) {
        Alert detail = new Alert(Alert.AlertType.INFORMATION);
        detail.setTitle("Detail Parsel");
        detail.setHeaderText("Informasi Parsel " + parsel.getId());
        
        String info = String.format(
            "ID: %s\nDimensi: %s\nBerat: %d gram\nJenis: %s\nStatus: %s\nVolume: %.2f cm³",
            parsel.getId(),
            parsel.getDimensiFormatted(),
            parsel.getBeratGram(),
            parsel.getJenisBarang(),
            ParselStatusHelper.getStatusDisplay(parsel.getStatus()),
            (double) parsel.getPanjangCm() * parsel.getLebarCm() * parsel.getTinggiCm()
        );
        
        detail.setContentText(info);
        detail.showAndWait();
    }

    private void tampilkanAlert(Alert.AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public void refreshData() {
        muatData();
    }


    // Method untuk mendapatkan parsel yang tersedia untuk pengiriman
    public List<Parsel> getParselTersedia() {
        return daftarParsel.stream()
            .filter(p -> ParselStatusHelper.bisaDipilihUntukPengiriman(p.getStatus()))
            .collect(Collectors.toList());
    }
    
     // Method untuk update status parsel saat dimasukkan ke pengiriman
     // Dipanggil dari ManajemenPengiriman
    public void assignParselKePengiriman(String idParsel) {
        try {
            Parsel parsel = parselRepository.findById(idParsel);
            if (parsel != null && ParselStatusHelper.bisaDipilihUntukPengiriman(parsel.getStatus())) {
                parsel.setStatus(ParselStatusHelper.updateStatusKedalamPengiriman());
                parselRepository.update(parsel);
                muatData(); // Refresh display
            }
        } catch (Exception e) {
            System.err.println("Error assign parsel ke pengiriman: " + e.getMessage());
        }
    }
    
    // Method untuk update status parsel saat pengiriman selesai
    public void selesaikanPengirimanParsel(String idParsel) {
        try {
            Parsel parsel = parselRepository.findById(idParsel);
            if (parsel != null) {
                parsel.setStatus(ParselStatusHelper.updateStatusTerkirim());
                parselRepository.update(parsel);
                muatData(); // Refresh display
            }
        } catch (Exception e) {
            System.err.println("Error selesaikan pengiriman parsel: " + e.getMessage());
        }
    }
}