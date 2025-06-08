package com.labpro.controller;

import com.labpro.model.Pengiriman;
import com.labpro.model.Status;
import com.labpro.plugin.PluginContext;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;

import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class PluginAnalyticsController implements Initializable {

    @FXML
    private PieChart deliveryStatusPieChart;
    @FXML
    private Button refreshChartButton;

    private PluginContext pluginContext;

    public void setPluginContext(PluginContext context) {
        this.pluginContext = context;
        System.out.println("DEBUG (Controller): PluginContext set in PluginAnalyticsController.");
        // Panggil update data setelah konteks diset
        updateChartData();
    }

    public PluginAnalyticsController() {
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("DEBUG (Controller): PluginAnalyticsController initialized.");
        if (refreshChartButton != null) {
            System.out.println("DEBUG (Controller): Refresh button clicked.");
            refreshChartButton.setOnAction(event -> updateChartData());
        }
    }

    private void updateChartData() {
        if (pluginContext == null || pluginContext.getPengirimanList() == null) {
            System.err.println("PluginAnalyticsController: Konteks plugin atau daftar pengiriman belum tersedia.");
            Platform.runLater(() -> {
                deliveryStatusPieChart.setData(FXCollections.observableArrayList()); // Kosongkan chart
                deliveryStatusPieChart.setTitle("Ringkasan Status Pengiriman (Data Tidak Tersedia)");
            });
            return;
        }

        List<Pengiriman> allData = pluginContext.getPengirimanList();

        long berhasil = allData.stream().filter(p -> p.getStatus() == Status.Tiba_Di_Tujuan).count();
        long gagal = allData.stream().filter(p -> p.getStatus() == Status.Gagal).count();
        long dalamProses = allData.stream()
                .filter(p -> p.getStatus() != Status.Tiba_Di_Tujuan && p.getStatus() != Status.Gagal)
                .count();

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList(
                new PieChart.Data("Berhasil (" + berhasil + ")", berhasil),
                new PieChart.Data("Gagal (" + gagal + ")", gagal),
                new PieChart.Data("Dalam Proses (" + dalamProses + ")", dalamProses)
        );

        Platform.runLater(() -> {
            deliveryStatusPieChart.setData(chartData);
            deliveryStatusPieChart.setTitle("Ringkasan Status Pengiriman");
            System.out.println("Chart telah diperbarui dengan data terbaru dari " + allData.size() + " pengiriman.");
        });
    }
}