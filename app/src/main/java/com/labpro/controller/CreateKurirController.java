package com.labpro.controller;

import java.util.List;
import java.util.UUID;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Kurir;
import com.labpro.model.Kurir.JenisKelamin;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreateKurirController {
    @FXML private TextField inputNama;
    @FXML private ComboBox<JenisKelamin> inputGender;
    @FXML private DatePicker inputTanggalLahir;
    @FXML private TextField inputKendaraan;
    @FXML private TextField inputFotoPath;
    @FXML private Button btnSimpan;

    private Kurir kurirToUpdate = null;
    private KurirController parentController;

    public void initialize() {
        inputGender.getItems().addAll(JenisKelamin.values());

        btnSimpan.setOnAction(e -> {
            try {
                KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
                if (kurirToUpdate == null) {
                    Kurir baru = new Kurir(
                        UUID.randomUUID().toString(),
                        inputNama.getText(),
                        inputGender.getValue(),
                        inputFotoPath.getText(),
                        inputTanggalLahir.getValue(),
                        inputKendaraan.getText()
                    );
                    repo.save(baru);
                } else {
                    kurirToUpdate.setNama(inputNama.getText());
                    kurirToUpdate.setJenisKelamin(inputGender.getValue());
                    kurirToUpdate.setFotoPath(inputFotoPath.getText());
                    kurirToUpdate.setTanggalLahir(inputTanggalLahir.getValue());
                    kurirToUpdate.setJenisKendaraan(inputKendaraan.getText());
                    repo.update(kurirToUpdate);
                }
                closeWindow();
            } catch (Exception ex) {
                new Alert(Alert.AlertType.ERROR, "Gagal menyimpan: " + ex.getMessage()).showAndWait();
            }
        });
    }

    public void setKurirToUpdate(Kurir k) {
        this.kurirToUpdate = k;
        inputNama.setText(k.getNama());
        inputGender.setValue(k.getJenisKelamin());
        inputTanggalLahir.setValue(k.getTanggalLahir());
        inputKendaraan.setText(k.getJenisKendaraan());
        inputFotoPath.setText(k.getFotoPath());
    }

    public void setParentController(KurirController controller) {
        this.parentController = controller;
    }

    private void closeWindow() {
        Stage stage = (Stage) btnSimpan.getScene().getWindow();
        stage.close();
        if (parentController != null) parentController.refreshList();
    }
}
