package com.labpro.plugins.analytics;

import com.labpro.model.Pengiriman;
import com.labpro.model.Status;
import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginContext;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Ini adalah implementasi konkret dari sebuah plugin.
 * Tugasnya adalah menyediakan widget Pie Chart untuk menganalisis status pengiriman.
 */
public class AnalyticsChartPlugin implements Plugin {

    private PluginContext context;
    private PieChart pieChart;

    @Override
    public String getName() {
        return "Analytics Status Pengiriman";
    }

    @Override
    public String getDescription() {
        return "Menampilkan ringkasan visual status pengiriman yang telah Selesai atau Gagal.";
    }

    @Override
    public void onEnable(PluginContext context) {
        // Simpan konteks saat plugin diaktifkan
        this.context = context;
        System.out.println("Plugin '" + getName() + "' telah diaktifkan.");
    }

    @Override
    public void onDisable() {
        System.out.println("Plugin '" + getName() + "' telah di-nonaktifkan.");
    }

    @Override
    public Optional<Node> getWidget() {
        // 1. Buat komponen utama: PieChart
        pieChart = new PieChart();
        pieChart.setTitle("Ringkasan Status Pengiriman");

        // 2. Buat tombol untuk me-refresh data secara manual
        Button refreshButton = new Button("Refresh Chart");
        refreshButton.setOnAction(e -> updateChartData());

        // 3. Bungkus semuanya dalam satu wadah (VBox)
        VBox widgetContainer = new VBox(15, pieChart, refreshButton);
        widgetContainer.setAlignment(Pos.CENTER);
        widgetContainer.setStyle("-fx-padding: 10; -fx-background-color: #f9f9f9; -fx-border-color: #ccc; -fx-border-width: 1;");

        // 4. Panggil sekali untuk mengisi data awal
        updateChartData();

        // 5. Kembalikan wadah tersebut sebagai hasil
        return Optional.of(widgetContainer);
    }

    /**
     * Metode internal untuk mengambil data terbaru dan memperbarui chart.
     */
    private void updateChartData() {
        // Pengaman, jangan lakukan apa-apa jika konteks belum siap.
        if (context == null || context.getPengirimanList() == null) {
            System.err.println("Gagal update chart: Konteks atau List Pengiriman belum tersedia.");
            return;
        }

        // ================== PERUBAHAN UTAMA ADA DI SINI ==================
        // Langsung ambil List dari konteks.
        // Karena list ini adalah referensi ke list statis di repository,
        // datanya akan selalu up-to-date.
        List<Pengiriman> allData = context.getPengirimanList();
        // ===============================================================

        // Hitung statistik
        long berhasil = allData.stream().filter(p -> p.getStatus() == Status.Tiba_Di_Tujuan).count();
        long gagal = allData.stream().filter(p -> p.getStatus() == Status.Gagal).count();
        long lainnya = allData.size() - berhasil - gagal;

        // Siapkan data untuk chart
        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList(
                new PieChart.Data("Berhasil (" + berhasil + ")", berhasil),
                new PieChart.Data("Gagal (" + gagal + ")", gagal),
                new PieChart.Data("Dalam Proses (" + lainnya + ")", lainnya)
        );

        // Update UI harus selalu di dalam Platform.runLater() untuk keamanan thread
        Platform.runLater(() -> {
            pieChart.setData(chartData);
        });

        System.out.println("Chart telah diperbarui dengan data terbaru dari " + allData.size() + " pengiriman.");
    }
}
