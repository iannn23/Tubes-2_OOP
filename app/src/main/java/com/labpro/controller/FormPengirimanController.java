package com.labpro.controller;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.stage.Stage;

import com.labpro.model.Pengiriman;
import com.labpro.model.Pengiriman.TipePengiriman;
import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.ParselRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Status;
import com.labpro.model.CustomInformation;
import com.labpro.model.Kurir;
import com.labpro.model.Parsel;

public class FormPengirimanController {

    private PengirimanController parentController;
    @FXML private ComboBox<Kurir> comboKurir;
    
    @FXML
    private TextField fieldTujuan;
    @FXML
    private ComboBox<TipePengiriman> comboTipe;
    @FXML
    private ComboBox<Status> comboStatus;

    @FXML
    private Button  btnSimpan;
    @FXML
    private Button btnBatal;

    @FXML
    private TextField fieldNamaPengirim;
    @FXML
    private TextField fieldNoTelpPengirim;
    @FXML
    private TextField fieldNamaPenerima;
    @FXML
    private TextField fieldNoTelpPenerima;

    @FXML
    private TextField fieldPathDokumenPajak;

    private Pengiriman pengiriman;

    @FXML
    private TableView<Parsel> tableParcel;
    @FXML
    private TableColumn<Parsel, Boolean> colSelect;
    @FXML
    private TableColumn<Parsel, String> colNama;
    @FXML
    private TableColumn<Parsel, Double> colBerat;
    @FXML
    private TableColumn<Parsel, String> colJenis;

    private ObservableList<Parsel> parcelList = FXCollections.observableArrayList();
    private Map<Parsel, BooleanProperty> selectedMap = new HashMap<>();

    @FXML
    public void initialize() {
        comboTipe.getItems().setAll(TipePengiriman.values());
        comboStatus.getItems().setAll(Status.values());
        DataAdapter<List<Kurir>> kuriAdapter = new JSONAdapter<>(
                            new TypeReference<List<Kurir>>() {
                            });
        KurirRepository kurirRepo = new KurirRepository(kuriAdapter);
        List<Kurir> listKurir = kurirRepo.findAll();
        comboKurir.setItems(FXCollections.observableArrayList(listKurir));
        comboKurir.setCellFactory(lv -> new ListCell<Kurir>() {
            @Override
            protected void updateItem(Kurir kurir, boolean empty) {
                super.updateItem(kurir, empty);
                if (empty || kurir == null) {
                    setText(null);
                } else {
                    setText(kurir.getNama() + " (" + kurir.getId() + ")");
                }
            }
        });

        comboKurir.setButtonCell(new ListCell<Kurir>() {
            @Override
            protected void updateItem(Kurir kurir, boolean empty) {
                super.updateItem(kurir, empty);
                if (empty || kurir == null) {
                    setText(null);
                } else {
                    setText(kurir.getNama() + " (" + kurir.getId() + ")");
                }
            }
        });

        DataAdapter<List<Parsel>> parselAdapter = new JSONAdapter<>(new TypeReference<List<Parsel>>() {});
        ParselRepository parselRepo = new ParselRepository(parselAdapter);
        for( Parsel p : parselRepo.findAll()) {
            if (!p.isRegistered()) {
                parcelList.add(p);
            }
        }
        colNama.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));
        colBerat.setCellValueFactory(data -> new SimpleDoubleProperty(data.getValue().getBeratGram()).asObject());
        colJenis.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getJenisBarang()));

        colSelect.setCellValueFactory(data -> {
            Parsel p = data.getValue();
            BooleanProperty selected = selectedMap.computeIfAbsent(p, key -> new SimpleBooleanProperty(false));
            return selected;
        });
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
        tableParcel.setItems(parcelList);

        tableParcel.setEditable(true);
        colSelect.setEditable(true);
        colSelect.setCellFactory(CheckBoxTableCell.forTableColumn(colSelect));
    }
    @FXML
    public void onSimpanClicked() {
        if (fieldTujuan.getText().isEmpty() || fieldNamaPengirim.getText().isEmpty() ||
            fieldNoTelpPengirim.getText().isEmpty() || fieldNamaPenerima.getText().isEmpty() ||
            fieldNoTelpPenerima.getText().isEmpty()) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Input Tidak Lengkap");
                alert.setHeaderText("Mohon lengkapi semua field yang diperlukan.");
                alert.setContentText("Pastikan semua field telah diisi.");
                alert.showAndWait();
                return;
            };
        handleSimpan();
        ((Stage) btnSimpan.getScene().getWindow()).close();
    }

    @FXML
    public void onBatalClicked() {
        ((Stage) btnBatal.getScene().getWindow()).close();
    }

    public void handleSimpan() {
        if (pengiriman == null) {
            System.out.println("Creating new Pengiriman");
                try {
                    pengiriman = new Pengiriman();
                    pengiriman.setTujuan(fieldTujuan.getText());
                    pengiriman.setTipe(comboTipe.getValue());
                    pengiriman.setStatus(comboStatus.getValue());
                    pengiriman.setNamaPengirim(fieldNamaPengirim.getText());
                    pengiriman.setNoTelpPengirim(fieldNoTelpPengirim.getText());
                    pengiriman.setNamaPenerima(fieldNamaPenerima.getText());
                    pengiriman.setNoTelpPenerima(fieldNoTelpPenerima.getText());
                    pengiriman.setKurir(comboKurir.getValue());
                    List<Parsel> parcelTerpilih = selectedMap.entrySet().stream()
                            .filter(entry -> entry.getValue().get())
                            .map(Map.Entry::getKey)
                            .collect(Collectors.toList());

                    pengiriman.setListParsel(parcelTerpilih);
                    for (Parsel p : parcelTerpilih) {
                        p.setStatus("Registered");
                    }
                    pengiriman.setTanggalPembuatan(LocalDateTime.now());
                    pengiriman.setTanggalDiperbarui(LocalDateTime.now());
                    pengiriman.addLogStatus(comboStatus.getValue());

                    DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(
                            new TypeReference<List<Pengiriman>>() {
                            });
                    PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);

                    int size = pengirimanRepo.findAll().size() + 1;
                    if (comboTipe.getValue() == TipePengiriman.Internasional) {
                        String kodePajak = String.format("DJP-%03d", size);
                        pengiriman.setCustomInfo(new CustomInformation(
                                kodePajak, fieldPathDokumenPajak.getText()));
                    } else {
                        pengiriman.setCustomInfo(null);
                    }


                    String idPengiriman = String.format("PENG-%04d-%02d", LocalDateTime.now().getYear(), size);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("ddMMyyyy");
                    String tanggal = LocalDateTime.now().format(formatter);
                    String noResi = String.format("RESI-%03d-%s", size, tanggal);
                    pengiriman.setId(idPengiriman);
                    pengiriman.setNoResi(noResi);

                    pengirimanRepo.save(pengiriman);
                    ParselRepository parselRepo = new ParselRepository(new JSONAdapter<>(new TypeReference<List<Parsel>>() {}));
                    for (Parsel p : parcelTerpilih) {
                        parselRepo.update(p);
                    }
                    pengiriman = null;

                } catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Kesalahan Input");
                    alert.setHeaderText("Gagal membuat pengiriman baru");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                } 
        }
        else {
            System.out.println("Updating Pengiriman: " + pengiriman.getId());
                try{
                    pengiriman.setTujuan(fieldTujuan.getText());
                    pengiriman.setTipe(comboTipe.getValue());
                    pengiriman.setNamaPengirim(fieldNamaPengirim.getText());
                    pengiriman.setNoTelpPengirim(fieldNoTelpPengirim.getText());
                    pengiriman.setNamaPenerima(fieldNamaPenerima.getText());
                    pengiriman.setNoTelpPenerima(fieldNoTelpPenerima.getText());
                    pengiriman.setTanggalDiperbarui(LocalDateTime.now());
                    pengiriman.setKurir(comboKurir.getValue());
                    if (pengiriman.getStatus() != comboStatus.getValue()) {
                        pengiriman.setStatus(comboStatus.getValue());
                        pengiriman.addLogStatus(comboStatus.getValue());
                    }

                    boolean check = false;
                    for (Map.Entry<Parsel, BooleanProperty> entry : selectedMap.entrySet()) {
                        if (entry.getValue().get()) {
                            check = true;
                            System.out.println("Parsel " + entry.getKey().getId() + " is selected.");
                            break;
                        }
                    }

                    if (!check) {
                        Alert alert = new Alert(Alert.AlertType.WARNING);
                        alert.setTitle("Tidak ada Parsel Terpilih");
                        alert.setHeaderText("Mohon pilih setidaknya satu parsel.");
                        alert.setContentText("Anda harus memilih setidaknya satu parsel untuk pengiriman ini.");
                        alert.showAndWait();
                        return;
                    }

                    for (Map.Entry<Parsel, BooleanProperty> entry : selectedMap.entrySet()) {
                        Parsel p = entry.getKey();
                        if (entry.getValue().get() && !pengiriman.getListParsel().contains(p)) {
                            pengiriman.getListParsel().add(p);
                            p.setStatus("Registered");
                        }
                        else if( pengiriman.getListParsel().contains(p) && !entry.getValue().get()) {
                            pengiriman.getListParsel().remove(p);
                            p.setStatus("Unregistered");
                        }
                    }

                    if (comboTipe.getValue() == TipePengiriman.Internasional) {
                        CustomInformation customInfo = pengiriman.getCustomInfo();
                        customInfo.setPathDokumenPajak(fieldPathDokumenPajak.getText());
                    } else {
                        pengiriman.setCustomInfo(null);
                    }
                    DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(
                            new TypeReference<List<Pengiriman>>() {
                            });
                    PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
                    pengirimanRepo.update(pengiriman);
                    if (parentController != null) {
                        parentController.refreshList();
                    }
                    pengiriman = null;
                    ParselRepository parselRepo = new ParselRepository(new JSONAdapter<>(new TypeReference<List<Parsel>>() {}));

                    for (Map.Entry<Parsel, BooleanProperty> entry : selectedMap.entrySet()) {
                        Parsel p = entry.getKey();
                        parselRepo.update(p);
                    }
                    ((Stage) btnSimpan.getScene().getWindow()).close();
                }
                catch (Exception e) {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle("Kesalahan Input");
                    alert.setHeaderText("Gagal memperbarui pengiriman");
                    alert.setContentText(e.getMessage());
                    alert.showAndWait();
                };          
        }
    }

    public void setParentController(PengirimanController controller) {
        this.parentController = controller;
    }

    public void setPengirimanToUpdate(Pengiriman pengiriman) {
        this.pengiriman = pengiriman;

        System.out.println("Setting pengiriman to update: " + pengiriman.getId());
        fieldNamaPengirim.setText(pengiriman.getNamaPengirim());
        fieldNoTelpPengirim.setText(pengiriman.getNoTelpPengirim());
        fieldNamaPenerima.setText(pengiriman.getNamaPenerima());
        fieldNoTelpPenerima.setText(pengiriman.getNoTelpPenerima());
        fieldPathDokumenPajak.setText(pengiriman.getCustomInfo() != null ? pengiriman.getCustomInfo().getPathDokumenPajak() : "");
        fieldTujuan.setText(pengiriman.getTujuan());
        comboTipe.setValue(pengiriman.getTipe());
        comboStatus.setValue(pengiriman.getStatus());
        comboKurir.setValue(pengiriman.getKurir());
        if (pengiriman != null && (pengiriman.getStatus().toString() == Status.Tiba_Di_Tujuan.toString()
                || pengiriman.getStatus().toString() == Status.Gagal.toString()
                || pengiriman.getStatus().toString() == Status.Dikirim.toString())) {
            fieldNamaPenerima.setDisable(true);
            fieldNoTelpPenerima.setDisable(true);
            fieldNamaPengirim.setDisable(true);
            fieldNoTelpPengirim.setDisable(true);
            fieldTujuan.setDisable(true);
            comboTipe.setDisable(true);
            comboKurir.setDisable(true);
            fieldPathDokumenPajak.setDisable(true);
            tableParcel.setDisable(true);
        }
        for (Parsel p : pengiriman.getListParsel()) {
            BooleanProperty selected = new SimpleBooleanProperty(true);
            selectedMap.put(p, selected);
            parcelList.add(p);
        }
        parcelList.sort((p1, p2) -> p1.getId().compareTo(p2.getId()));
    }
}
