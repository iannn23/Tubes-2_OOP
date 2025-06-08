package com.labpro;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Kurir;
import com.labpro.model.Pengiriman;
import com.labpro.model.Status;

public class DashboardController implements Initializable{
    @FXML private Label dashboardClockLabel;
    @FXML private Label dashboardDateLabel;
    @FXML private Label pengirimanDomestik;
    @FXML private Label pengirimanInternasional;
    @FXML private Label kurirAktif;
    @FXML private Label totalPengiriman;
    @FXML private Label jumlahBerhasilLabel;
    @FXML private Label jumlahDiprosesLabel;
    @FXML private Label jumlahMenungguLabel;
    @FXML private Label jumlahGagalLabel;

    private List<Pengiriman> listPengiriman;
    private List<Kurir> listKurir;
    private int jumlahBerhasil;
    private int jumlahDiproses;
    private int jumlahMenunggu;
    private int jumlahGagal;
    private int jumlahPengirimanDomestik;
    private int jumlahPengirimanInternasional;

    public void updateClock(String time, String date) {
        if (dashboardClockLabel != null) dashboardClockLabel.setText(time);
        if (dashboardDateLabel != null) dashboardDateLabel.setText(date);
    }

    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        if (dashboardClockLabel != null) dashboardClockLabel.setText("00:00:00");
        if (dashboardDateLabel != null) dashboardDateLabel.setText("01-01-2023");

        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        listPengiriman = pengirimanRepo.findAll();

        DataAdapter<List<Kurir>> kurirAdapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        listKurir = new KurirRepository(kurirAdapter).findAll();

        jumlahBerhasil = 0;
        jumlahDiproses = 0;
        jumlahMenunggu = 0;
        jumlahGagal = 0;
        jumlahPengirimanDomestik = 0;
        jumlahPengirimanInternasional = 0;
        for (Pengiriman pengiriman : listPengiriman) {
            if (pengiriman.getStatus() == Status.Tiba_Di_Tujuan) {
                jumlahBerhasil++;
            } else if (pengiriman.getStatus() == Status.Diproses || pengiriman.getStatus() == Status.Dikirim) {
                jumlahDiproses++;
            } else if (pengiriman.getStatus() == Status.Menunggu) {
                jumlahMenunggu++;
            } else if (pengiriman.getStatus() == Status.Gagal) {
                jumlahGagal++;
            }
            if (pengiriman.getTipe() == Pengiriman.TipePengiriman.Domestik) {
                jumlahPengirimanDomestik++;
            } else {
                jumlahPengirimanInternasional++;
            }
        }
    
        pengirimanDomestik.setText(String.valueOf(jumlahPengirimanDomestik));
        pengirimanInternasional.setText(String.valueOf(jumlahPengirimanInternasional));
        kurirAktif.setText(String.valueOf(listKurir.size()));
        totalPengiriman.setText(String.valueOf(listPengiriman.size()));
        jumlahBerhasilLabel.setText(String.valueOf(jumlahBerhasil));    
        jumlahDiprosesLabel.setText(String.valueOf(jumlahDiproses));
        jumlahMenungguLabel.setText(String.valueOf(jumlahMenunggu));
        jumlahGagalLabel.setText(String.valueOf(jumlahGagal));
    }

}