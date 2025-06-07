package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.model.Kurir;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

public class ManajemenKurirController implements Initializable {

    private final int itemsPerPage = 5;
    private int currentPage = 0;

    private List<Kurir> listKurir;

    @FXML private VBox kurirContainer;
    @FXML private Button nextButton, prevButton;
    @FXML private Button btnTambahKurir;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refreshList();

        nextButton.setOnAction(e -> {
            if ((currentPage + 1) * itemsPerPage < listKurir.size()) {
                currentPage++;
                loadPage(currentPage);
            }
        });

        prevButton.setOnAction(e -> {
            if (currentPage > 0) {
                currentPage--;
                loadPage(currentPage);
            }
        });

        btnTambahKurir.setOnAction(e -> showCreateForm());
    }

    public void refreshList() {
        KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
        listKurir = new ArrayList<>(repo.findAll());
        loadPage(currentPage);
    }

    private void loadPage(int page) {
        kurirContainer.getChildren().clear();
        int start = page * itemsPerPage;
        int end = Math.min(start + itemsPerPage, listKurir.size());

        for (int i = start; i < end; i++) {
            kurirContainer.getChildren().add(createKurirBox(listKurir.get(i)));
        }

        prevButton.setDisable(currentPage == 0);
        nextButton.setDisable(end >= listKurir.size());
    }

    private HBox createKurirBox(Kurir k) {
        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: white; -fx-padding: 10 15; -fx-background-radius: 8;");
        box.setPrefHeight(40);

        //Kolom
        Label id = new Label(k.getId());
        Label nama = new Label(k.getNama());
        Label gender = new Label(k.getJenisKelamin().name());
        Label umur = new Label(k.getUmur() + " tahun");
        Label kendaraan = new Label(k.getJenisKendaraan());

        // Foto sebagai thumbnail
        ImageView fotoView = new ImageView();
        try {
            fotoView.setImage(new Image("file:" + k.getFotoPath(), 50, 50, true, true));
        } catch (Exception e) {
            fotoView.setImage(new Image("/image/default-avatar.png", 50, 50, true, true));
        }
        fotoView.setPreserveRatio(true);
        fotoView.setFitHeight(40);

        // Klik thumbnail untuk preview
        fotoView.setOnMouseClicked(e -> {
            Stage previewStage = new Stage();
            ImageView fullView = new ImageView(new Image("file:" + k.getFotoPath()));
            fullView.setPreserveRatio(true);
            fullView.setFitWidth(400);

            Scene scene = new Scene(new VBox(fullView), 420, 420);
            previewStage.setTitle("Foto: " + k.getNama());
            previewStage.setScene(scene);
            previewStage.show();
        });

        // Tombol Edit
        ImageView iconEdit = new ImageView(new Image(getClass().getResource("/image/edit.png").toExternalForm()));
        iconEdit.setFitHeight(20); iconEdit.setFitWidth(20);
        Button btnEdit = new Button("", iconEdit);
        btnEdit.getStyleClass().add("icon-button");
        btnEdit.setOnAction(e -> showUpdateForm(k));

        // Tombol Delete
        ImageView iconDelete = new ImageView(new Image(getClass().getResource("/image/Trash 2.png").toExternalForm()));
        iconDelete.setFitHeight(20); iconDelete.setFitWidth(20);
        Button btnDelete = new Button("", iconDelete);
        btnDelete.getStyleClass().add("icon-button");
        btnDelete.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus kurir ini?", ButtonType.YES, ButtonType.NO);
            alert.setTitle("Konfirmasi");
            alert.setHeaderText("Hapus Kurir: " + k.getNama());
            if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
                repo.delete(k.getId());
                refreshList();
            }
        });

        // Penataan kolom dan tombol
    id.setPrefWidth(80);
    fotoView.setFitWidth(40);
    nama.setPrefWidth(150);
    gender.setPrefWidth(150);
    umur.setPrefWidth(120);
    kendaraan.setPrefWidth(150);


    Region spacer = new Region();
    HBox.setHgrow(spacer, Priority.ALWAYS);

    HBox actions = new HBox(10, btnEdit, btnDelete);
    box.getChildren().addAll(id, fotoView, nama, gender, umur, kendaraan, spacer, actions);
    return box;
    }


    private void showCreateForm() {
        try {
            URL fxmlUrl = getClass().getResource("/fxml/CreateKurir.fxml");
            if (fxmlUrl == null) {
                  throw new IOException("FXML not found: /fxml/CreateKurir.fxml");
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            VBox pane = loader.load();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Tambah Kurir");
            dialog.getDialogPane().setContent(pane);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.showAndWait();

            refreshList();

        } catch (IOException e) {
            e.printStackTrace();
            showError("Gagal membuka form tambah kurir", e.getMessage());
        }
    }

    private void showUpdateForm(Kurir kurir) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/CreateKurir.fxml"));
            VBox pane = loader.load();

            CreateKurirController controller = loader.getController();
            controller.setKurirToUpdate(kurir);
            controller.setParentController(this);

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Edit Kurir");
            dialog.getDialogPane().setContent(pane);
            dialog.getDialogPane().getButtonTypes().addAll(ButtonType.CLOSE);
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.showAndWait();

            refreshList();
        } catch (IOException e) {
            showError("Gagal membuka form edit kurir", e.getMessage());
        }
    }

    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
    @FXML
    private void onTambahKurir() throws IOException {
        Parent form = FXMLLoader.load(getClass().getResource("/fxml/createKurir.fxml"));
        Stage stage = new Stage();
        stage.setScene(new Scene(form));
        stage.setTitle("Tambah Kurir");
        stage.show();
    }
}