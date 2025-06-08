package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.AkunRepository;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Akun;
import com.labpro.model.Kurir;
import com.labpro.model.Pengiriman;
import com.labpro.model.Status;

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
import javafx.scene.control.TextField;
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
    @FXML private TextField searchField;
    @FXML private Button searchButton;

    private List<Kurir> allKurirs;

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
        allKurirs = new ArrayList<>(listKurir);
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

    private Label createStyledLabel(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 12px;");
        return label;
    }

    private HBox createKurirBox(Kurir k) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", new Locale("id", "ID"));

        HBox box = new HBox(20);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setStyle("-fx-background-color: white; -fx-padding: 10 15; -fx-background-radius: 8;");
        box.setPrefHeight(40);

        Label id = createStyledLabel(k.getId());
        Label nama = createStyledLabel(k.getNama());
        Label gender = createStyledLabel(k.getJenisKelamin().name());
        Label tanggalLahir = createStyledLabel(k.getTanggalLahir().format(formatter));
        Label kendaraan = createStyledLabel(k.getJenisKendaraan());

        ImageView fotoView = new ImageView();
        try {
            fotoView.setImage(new Image("file:" + k.getFotoPath(), 50, 50, true, true));
        } catch (Exception e) {
            fotoView.setImage(new Image("/image/default-avatar.png", 50, 50, true, true));
        }
        fotoView.setPreserveRatio(true);
        fotoView.setFitHeight(40);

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

        ImageView iconEdit = new ImageView(new Image(getClass().getResource("/image/edit.png").toExternalForm()));
        iconEdit.setFitHeight(20); iconEdit.setFitWidth(20);
        Button btnEdit = new Button("", iconEdit);
        btnEdit.getStyleClass().add("icon-button");
        btnEdit.setOnAction(e -> showUpdateForm(k));
        btnEdit.setStyle("-fx-padding: 4;");

        ImageView iconDelete = new ImageView(new Image(getClass().getResource("/image/Trash 2.png").toExternalForm()));
        iconDelete.setFitHeight(20); iconDelete.setFitWidth(20);
        Button btnDelete = new Button("", iconDelete);
        btnDelete.setStyle("-fx-padding: 4;");
        btnDelete.getStyleClass().add("icon-button");
        btnDelete.setOnAction(e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Hapus kurir ini?", ButtonType.YES, ButtonType.NO);
            alert.setTitle("Konfirmasi");
            alert.setHeaderText("Hapus Kurir: " + k.getNama());
            if (alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES) {
                KurirRepository repo = new KurirRepository(new JSONAdapter<>(new TypeReference<List<Kurir>>() {}));
                repo.delete(k.getId());

                AkunRepository akunRepo = new AkunRepository(new JSONAdapter<>(new TypeReference<List<Akun>>() {}));
                akunRepo.delete(k.getId());

                PengirimanRepository pengirimanRepo = new PengirimanRepository(new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {}));
                List<Pengiriman> semuaPengiriman = pengirimanRepo.findAll();
                for (Pengiriman p : semuaPengiriman) {
                    if (p.getKurir().getId() != null && p.getKurir().getId().equals(k.getId())) {
                        if (p.getStatus() == Status.Menunggu_Kurir || p.getStatus() == Status.Dikirim) {
                            p.setStatus(Status.Gagal);
                        }
                    }
                pengirimanRepo.update(p);
                }
                refreshList();
            }
        });

        id.setPrefWidth(80);
        fotoView.setFitWidth(40);
        nama.setPrefWidth(120);
        gender.setPrefWidth(150);
        tanggalLahir.setPrefWidth(150);
        kendaraan.setPrefWidth(150);


        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox actions = new HBox(10, btnEdit, btnDelete);
        actions.setAlignment(Pos.CENTER);
        actions.setPrefHeight(40);
        box.getChildren().addAll(id, fotoView, nama, gender, tanggalLahir, kendaraan, spacer, actions);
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

    private void renderKurirTable(List<Kurir> kurirs) {
        kurirContainer.getChildren().clear();
        listKurir = kurirs;
        currentPage = 0;
        loadPage(currentPage);
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().toLowerCase().trim();
        if (keyword.isEmpty()) {
            renderKurirTable(allKurirs);
            return;
        }

        List<Kurir> filtered = allKurirs.stream()
            .filter(kurir ->
                kurir.getId().toLowerCase().contains(keyword) ||
                kurir.getNama().toLowerCase().contains(keyword) ||
                kurir.getJenisKendaraan().toLowerCase().contains(keyword)
            )
            .collect(Collectors.toList());

        renderKurirTable(filtered);
    }

}