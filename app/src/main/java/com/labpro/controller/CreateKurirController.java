package com.labpro.controller;

import java.io.File;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.AkunRepository;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Akun;
import com.labpro.model.Kurir;
import com.labpro.model.Kurir.JenisKelamin;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class CreateKurirController {
   @FXML private TextField inputNama;
   @FXML private ComboBox<JenisKelamin> inputGender;
   @FXML private DatePicker inputTanggalLahir;
   @FXML private TextField inputKendaraan;
   @FXML private TextField inputFotoPath;
   @FXML private Button btnSimpan;
   @FXML private TextField inputUsername;
   @FXML private PasswordField inputPassword;
   @FXML private CheckBox showPasswordCheck;
   @FXML private TextField textPassword; 
   @FXML private ImageView fotoPreview;

   private final String DEFAULT_FOTO_PATH = "src/main/resources/image/icon - Copy (2).png";
   private String copiedImageFileName = null;

    private Kurir kurirToUpdate = null;
    private ManajemenKurirController parentController;

    public void initialize() {
        inputGender.getItems().addAll(JenisKelamin.values());
        fotoPreview.setImage(new Image(new File(DEFAULT_FOTO_PATH).toURI().toString()));

        inputPassword.textProperty().bindBidirectional(textPassword.textProperty());

        showPasswordCheck.selectedProperty().addListener((obs, wasSelected, isSelected) -> {
        textPassword.setVisible(isSelected);
        textPassword.setManaged(isSelected);

        inputPassword.setVisible(!isSelected);
        inputPassword.setManaged(!isSelected);
    });
    }

    @FXML
    public void onSimpanClicked() {
        try {

            if (inputUsername.getText().isBlank() || inputPassword.getText().isBlank()) {
               new Alert(Alert.AlertType.WARNING, "Username dan password tidak boleh kosong.").showAndWait();
               return;
            }
            // String path = inputFotoPath.getText().isBlank() ? DEFAULT_FOTO_PATH : inputFotoPath.getText();

            String finalFotoPath;
            if (copiedImageFileName != null) {
                finalFotoPath = "src/main/resources/image/" + copiedImageFileName;
            } else {
                finalFotoPath = inputFotoPath.getText().isBlank() ? DEFAULT_FOTO_PATH : inputFotoPath.getText();
            }
            KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
            AkunRepository akunRepo = new AkunRepository(new JSONAdapter<>(new TypeReference<List<Akun>>() {}));
            if (kurirToUpdate == null) {
                List<Kurir> allKurir = repo.findAll();
                String nextId = generateNextKurirId(allKurir);

               if (akunRepo.findByUsername(inputUsername.getText()) != null) {
                  new Alert(Alert.AlertType.WARNING, "Username sudah digunakan.").showAndWait();
                  return;
               }
                Kurir baru = new Kurir(
                    nextId,
                    inputNama.getText(),
                    inputGender.getValue(),
                    inputFotoPath.getText(),
                    inputTanggalLahir.getValue(),
                    inputKendaraan.getText()
                );
               baru.setUsername(inputUsername.getText());
               baru.setPassword(inputPassword.getText());
               baru.setAdmin(false);
            //    baru.setFotoPath(path);
                baru.setFotoPath(finalFotoPath);
               repo.save(baru);

               Akun akunBaru = Akun.buatAkun(nextId, inputUsername.getText(), inputPassword.getText(), false);
               akunRepo.save(akunBaru);
            } else {
               kurirToUpdate.setNama(inputNama.getText());
               kurirToUpdate.setJenisKelamin(inputGender.getValue());
               kurirToUpdate.setFotoPath(inputFotoPath.getText());
               kurirToUpdate.setTanggalLahir(inputTanggalLahir.getValue());
               kurirToUpdate.setJenisKendaraan(inputKendaraan.getText());
               kurirToUpdate.setUsername(inputUsername.getText());
               kurirToUpdate.setPassword(inputPassword.getText());
               kurirToUpdate.setAdmin(false);
            //    kurirToUpdate.setFotoPath(path);
               kurirToUpdate.setFotoPath(finalFotoPath);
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
        inputUsername.setText(k.getUsername());
        inputPassword.setText(k.getPassword());

        inputFotoPath.setText(k.getFotoPath());

        String path = k.getFotoPath() != null && !k.getFotoPath().isBlank()
            ? k.getFotoPath()
            : DEFAULT_FOTO_PATH;

        fotoPreview.setImage(new Image(new File(path).toURI().toString()));
    }
    
    @FXML
    public void onUploadFotoClicked() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Pilih Foto Profil");
        fileChooser.getExtensionFilters().addAll(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg")
        );
        File selectedFile = fileChooser.showOpenDialog(btnSimpan.getScene().getWindow());

        if (selectedFile != null) {
            // inputFotoPath.setText(selectedFile.getAbsolutePath());
            // fotoPreview.setImage(new Image(selectedFile.toURI().toString()));

             try {
            // Tentukan nama file dan folder tujuan
            String targetDir = "src/main/resources/image/";
            String fileName = System.currentTimeMillis() + "_" + selectedFile.getName(); // nama unik
            File targetFile = new File(targetDir + fileName);

            // Salin file
            java.nio.file.Files.copy(
                selectedFile.toPath(),
                targetFile.toPath(),
                java.nio.file.StandardCopyOption.REPLACE_EXISTING
            );

            // Simpan nama file saja (relatif path)
            copiedImageFileName = fileName;
            inputFotoPath.setText(targetFile.getAbsolutePath());
            fotoPreview.setImage(new Image(targetFile.toURI().toString()));

        } catch (Exception e) {
            new Alert(Alert.AlertType.ERROR, "Gagal upload gambar: " + e.getMessage()).showAndWait();
        }
        }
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