package com.labpro.controller;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.ParselRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Parsel;
import com.labpro.model.Pengiriman;
import com.labpro.model.SearchSystem.KeywordSpecification;
import com.labpro.model.SearchSystem.MainSearcher;
import com.labpro.model.SearchSystem.Specification;
import com.labpro.model.SearchSystem.StatusSpecification;
import com.labpro.model.SearchSystem.TipeSpecification;
import com.labpro.model.Status;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;



public class PengirimanController implements Initializable {
    private List<Pengiriman> listPengiriman;
    @FXML
    private Button nextButton;
    @FXML
    private Button SearchButton;

    @FXML
    private ToggleButton btnDomestik;
    @FXML
    private ToggleButton btnSemua;
    @FXML
    private ToggleButton btnInternasional;
    @FXML
    private ComboBox<Status> filterStatus;
    @FXML
    private TextField fieldPencarian;
    @FXML
    private Button prevButton;

    private final int itemsPerPage = 5;
    private int currentPage = 0;
    private MainSearcher pengirimanSearcher;
    
    @FXML
    private VBox pengirimanContainer;


    public PengirimanController(){
        listPengiriman = new ArrayList<>();
        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        listPengiriman = pengirimanRepo.findAll();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        listPengiriman = pengirimanRepo.findAll();
        pengirimanSearcher = new MainSearcher(listPengiriman);
        loadPage(currentPage);
        SearchButton.setOnAction(e -> handleSearch());

        filterStatus.getItems().setAll(com.labpro.model.Status.values());
        filterStatus.getItems().add(0, null); // Tambahkan opsi "Semua"
        filterStatus.setOnAction(e -> handleSearch());

        nextButton.setOnAction(e -> {
            if ((currentPage + 1) * itemsPerPage < listPengiriman.size()) {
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

        ToggleGroup toggleGroup = new ToggleGroup();
        btnSemua.setToggleGroup(toggleGroup);
        btnDomestik.setToggleGroup(toggleGroup);
        btnInternasional.setToggleGroup(toggleGroup);
        btnSemua.setSelected(true); 
        btnSemua.setOnAction(e -> handleSearch());
        btnDomestik.setOnAction(e -> handleSearch());
        btnInternasional.setOnAction(e -> handleSearch());
    }
    
    private void loadPage(int page) {
        pengirimanContainer.getChildren().clear();
        int start = page * itemsPerPage;
        int end = Math.min(start + itemsPerPage, listPengiriman.size());

        for (int i = start; i < end; i++) {
            pengirimanContainer.getChildren().add(createPengirimanBox(listPengiriman.get(i)));
        }

        prevButton.setDisable(currentPage == 0);
        nextButton.setDisable(end >= listPengiriman.size());
    }

    @FXML
    private void handleSearch() {
        Specification<Pengiriman> spec = p -> true;

        String keyword = fieldPencarian.getText();
        if (keyword != null && !keyword.isBlank()) {
            spec = spec.and(new KeywordSpecification(keyword));
        }


        Status selectedStatus = filterStatus.getValue();
        if (selectedStatus != null) {
            spec = spec.and(new StatusSpecification(selectedStatus));
        }

        if (btnDomestik.isSelected()) {
            spec = spec.and(new TipeSpecification(Pengiriman.TipePengiriman.Domestik));
        } else if (btnInternasional.isSelected()) {
            spec = spec.and(new TipeSpecification(Pengiriman.TipePengiriman.Internasional));
        }

        listPengiriman = new ArrayList<>(pengirimanSearcher.search(spec));
        currentPage = 0;
        loadPage(currentPage);
    }


    private Node createPengirimanBox(Pengiriman p) {
        HBox box = new HBox();
        box.setSpacing(30);
        box.setStyle("-fx-background-color: white; -fx-background-radius: 10; -fx-padding: 20 10 20 10; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 5, 0.5, 0, 2);");



        Label id = new Label(p.getId());
        id.setStyle("-fx-font-size: 12px;");

        Label tujuan = new Label(p.getTujuan());
        tujuan.setStyle("-fx-font-size: 12px;");

        Label tipe = new Label(p.getTipe().name());
        tipe.setStyle("-fx-font-size: 12px;");

        Label status = new Label(p.getStatus().toString());
        status.setStyle("-fx-font-size: 12px;");

        Label tanggalPembuatan = new Label(p.getTanggalPembuatan().getDayOfMonth() + " " +
                p.getTanggalPembuatan().getMonth() + " " +
                p.getTanggalPembuatan().getYear());
        tanggalPembuatan.setStyle("-fx-font-size: 12px;");

        Label tanggalDiperbarui = new Label(p.getTanggalDiperbarui().getDayOfMonth() + " " +
                p.getTanggalDiperbarui().getMonth() + " " +
                p.getTanggalDiperbarui().getYear());
        tanggalDiperbarui.setStyle("-fx-font-size: 12px;");
        id.setPrefWidth(150);
        tujuan.setPrefWidth(200);
        tipe.setPrefWidth(150);
        status.setPrefWidth(200);
        tanggalPembuatan.setPrefWidth(150);
        tanggalDiperbarui.setPrefWidth(150);
        id.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        tujuan.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        tipe.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        status.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        tanggalPembuatan.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        tanggalDiperbarui.setStyle("-fx-font-size: 12px; -fx-alignment: center;");
        status.setWrapText(true);
        tanggalPembuatan.setWrapText(true);
        tanggalDiperbarui.setWrapText(true);



        ImageView iconDetail = new ImageView(new Image(getClass().getResource("/image/Eye.png").toExternalForm()));
        iconDetail.setFitHeight(20);
        iconDetail.setFitWidth(20);
        Button btnDetail = new Button("",iconDetail);
        btnDetail.setOnAction(event -> {
            showDetailForm(p);
        });


        ImageView iconEdit = new ImageView(new Image(getClass().getResource("/image/edit.png").toExternalForm()));
        iconEdit.setFitHeight(20);
        iconEdit.setFitWidth(20);
        Button btnEdit = new Button("",iconEdit);
        btnEdit.setOnAction(event -> {
            showUpdateForm(p);
        });

        ImageView iconDelete = new ImageView(new Image(getClass().getResource("/image/Trash 2.png").toExternalForm()));
        iconDelete.setFitHeight(20);
        iconDelete.setFitWidth(20);
        Button btnDelete = new Button("",iconDelete);
        btnDelete.setOnAction(event -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Konfirmasi Hapus");
            alert.setHeaderText("Apakah Anda yakin ingin menghapus pengiriman ini?");
            alert.setContentText("Pengiriman ID: " + p.getId());

            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
                DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
                PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
                List<Parsel> parselList = p.getListParsel();
                DataAdapter<List<Parsel>> parselAdapter = new JSONAdapter<>(
                        new TypeReference<List<Parsel>>() {
                        });
                ParselRepository parselRepo = new ParselRepository(parselAdapter);
                for (Parsel parsel : parselList) {
                    parsel.setStatus("Unregistered");
                    parselRepo.update(parsel);
                }
                
                pengirimanRepo.delete(p.getId());
                refreshList();
            }
        });


        btnDetail.getStyleClass().add("icon-button");
        btnEdit.getStyleClass().add("icon-button");
        // btnEdit.setDisable(p.getStatus().toString()==Status.Tiba_Di_Tujuan.toString() || p.getStatus().toString()==Status.Gagal.toString() || p.getStatus().toString()==Status.Dikirim.toString());
        btnDelete.setDisable(p.getStatus().toString()==Status.Tiba_Di_Tujuan.toString() || p.getStatus().toString()==Status.Gagal.toString() || p.getStatus().toString()==Status.Dikirim.toString());
        btnDelete.getStyleClass().add("icon-button");
        HBox buttonBar = new HBox(btnDetail, btnEdit, btnDelete);
        buttonBar.setStyle("-fx-alignment: center; -fx-spacing: 15; -fx-padding: 0 0 0 30;");

        box.getChildren().addAll(id, tujuan,tipe, status, tanggalPembuatan, tanggalDiperbarui, buttonBar);
        return box;
    }
    

    @FXML
    private void createPengiriman() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/createPengiriman.fxml"));
            VBox pane = loader.load();

            Dialog<ButtonType> dialog = new Dialog<>();
            dialog.setTitle("Form Pengiriman");

            DialogPane dialogPane = dialog.getDialogPane();
            dialogPane.setContent(pane);
            dialogPane.getStylesheets().add(getClass().getResource("/css/form-style.css").toExternalForm());

            dialog.initModality(Modality.APPLICATION_MODAL);

            dialog.showAndWait();
            refreshList();

        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan IO");
            alert.setHeaderText("Gagal memuat data pengiriman");
            alert.setContentText("Terjadi kesalahan saat membaca atau menulis file.\nDetail: " + e.getMessage());
            alert.showAndWait();
        }
    }

    public void refreshList() {
        pengirimanContainer.getChildren().clear();

        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {
        });
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        listPengiriman = pengirimanRepo.findAll();
        loadPage(currentPage);
    }    

    @FXML
    private void showUpdateForm(Pengiriman pengiriman) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/createPengiriman.fxml"));
            Parent root = loader.load();

            FormPengirimanController formController = loader.getController();
            formController.setPengirimanToUpdate(pengiriman);
            formController.setParentController(this);
            Stage stage = new Stage();
            stage.setTitle("Update Pengiriman");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan");
            alert.setHeaderText("Gagal membuka form update");
            alert.setContentText("Detail: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void showDetailForm(Pengiriman pengiriman) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/detailPengiriman.fxml"));
            Parent root = loader.load();

            DetailPengirimanController formController = loader.getController();
            formController.setPengiriman(pengiriman);
            formController.setParentController(this);
            Stage stage = new Stage();
            stage.setTitle("Detail Pengiriman");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan");
            alert.setHeaderText("Gagal membuka form update");
            alert.setContentText("Detail: " + e.getMessage());
            alert.showAndWait();
        }
    }

}
