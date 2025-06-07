package com.labpro.controller;

import java.util.List;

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
    private ManajemenKurirController parentController;

    public void initialize() {
        inputGender.getItems().addAll(JenisKelamin.values());
    }

    @FXML
    public void onSimpanClicked() {
        try {
            KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
            if (kurirToUpdate == null) {
                List<Kurir> allKurir = repo.findAll();
                String nextId = generateNextKurirId(allKurir);
                Kurir baru = new Kurir(
                    nextId,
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
    }

    @FXML
    public void onBatalClicked() {
        Stage stage = (Stage) btnSimpan.getScene().getWindow();
        stage.close();
    }

    private String generateNextKurirId(List<Kurir> existingKurir) {
        int max = 0;
        for (Kurir k : existingKurir) {
            String id = k.getId(); // ex: "K007"
            try {
                int num = Integer.parseInt(id.substring(1)); // ambil 007 jadi 7
                if (num > max) max = num;
            } catch (NumberFormatException ignored) {}
        }
        return String.format("K%03d", max + 1);
    }

    public void setKurirToUpdate(Kurir k) {
        this.kurirToUpdate = k;
        inputNama.setText(k.getNama());
        inputGender.setValue(k.getJenisKelamin());
        inputTanggalLahir.setValue(k.getTanggalLahir());
        inputKendaraan.setText(k.getJenisKendaraan());
        inputFotoPath.setText(k.getFotoPath());
    }

    public void setParentController(ManajemenKurirController controller) {
        this.parentController = controller;
    }

    private void closeWindow() {
        Stage stage = (Stage) btnSimpan.getScene().getWindow();
        stage.close();
        if (parentController != null) parentController.refreshList();
    }
}
