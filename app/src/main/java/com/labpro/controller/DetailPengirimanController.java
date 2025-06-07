package com.labpro.controller;

import com.labpro.model.Pengiriman;
import com.labpro.model.Pengiriman.LogEntry;
import com.labpro.model.Parsel;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.format.DateTimeFormatter;

public class DetailPengirimanController {
    private Pengiriman pengiriman;
    private PengirimanController parentController;

    @FXML
    private Label pengirimanID;
    @FXML
    private Label pengirimanStatus;
    @FXML
    private Label pengirimanKurir;
    @FXML
    private Label pengirimanPengirim;
    @FXML
    private Label pengirimanPenerima;
    @FXML
    private Label pengirimanResi;
    @FXML
    private Label pengirimanTanggalBuat;
    @FXML
    private Label pengirimanTanggalUpdate;
    @FXML
    private Label pengirimanKodePajak;
    @FXML
    private Label dokumenPajak;

    @FXML
    private TableView<Parsel> tableParsel;
    @FXML
    private TableColumn<Parsel, String> colIdParsel;
    @FXML
    private TableColumn<Parsel, String> colDimensi;
    @FXML
    private TableColumn<Parsel, Double> colBerat;
    @FXML
    private TableColumn<Parsel, String> colJenisBarang;

    @FXML
    private TableView<LogEntry> tableLogStatus;
    @FXML
    private TableColumn<LogEntry, String> colDatetime;
    @FXML
    private TableColumn<LogEntry, String> colStatus;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH.mm");

    public void setPengiriman(Pengiriman pengiriman) {
        this.pengiriman = pengiriman;
        updateUI();
    }

    private void updateUI() {
        if (pengiriman == null)
            return;

        pengirimanID.setText(pengiriman.getId());
        pengirimanStatus.setText(pengiriman.getStatus().toString());
        pengirimanKurir.setText(pengiriman.getKurir() != null ? pengiriman.getKurir().getNama() : "-");
        pengirimanPengirim.setText(pengiriman.getNamaPengirim() + " / " + pengiriman.getNoTelpPengirim());
        pengirimanPenerima.setText(pengiriman.getNamaPenerima() + " / " + pengiriman.getNoTelpPenerima());
        pengirimanResi.setText(pengiriman.getNoResi());
        pengirimanTanggalBuat.setText(pengiriman.getTanggalPembuatan().format(formatter));
        pengirimanTanggalUpdate.setText(pengiriman.getTanggalDiperbarui().format(formatter));
        if (pengiriman.getCustomInfo()!=null){
            pengirimanKodePajak.setText(pengiriman.getCustomInfo().getKodePajak());
            dokumenPajak.setText(pengiriman.getCustomInfo().getPathDokumenPajak());
        }
        else{
            pengirimanKodePajak.setText("-");
            dokumenPajak.setText("-");
        }

        colIdParsel.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDimensi.setCellValueFactory(cellData -> {
            String formatted = cellData.getValue().getDimensiFormatted();
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });
        colBerat.setCellValueFactory(new PropertyValueFactory<>("beratGram"));
        colJenisBarang.setCellValueFactory(new PropertyValueFactory<>("jenisBarang"));
        tableParsel.getItems().setAll(pengiriman.getListParsel());

        colDatetime.setCellValueFactory(cellData -> {
            LogEntry entry = cellData.getValue();
            String formatted = entry.getTimestamp().format(formatter);
            return new javafx.beans.property.SimpleStringProperty(formatted);
        });

        colStatus.setCellValueFactory(cellData -> {
            LogEntry entry = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(entry.getStatus().toString());
        });

        tableLogStatus.getItems().setAll(pengiriman.getLogStatus().stream()
            .sorted((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()))
            .collect(java.util.stream.Collectors.toList()));
    }

    public void setParentController(PengirimanController controller) {
        this.parentController = controller;
    }
}