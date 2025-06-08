package com.labpro.plugins.analytics;

import com.labpro.plugin.Plugin;
import com.labpro.plugin.PluginContext;
import com.labpro.controller.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;

import java.io.IOException;
import java.net.URL;
import java.util.Optional;


public class AnalyticsChartPlugin implements Plugin {

    private PluginContext context;
    private PluginAnalyticsController controller; // Referensi ke controller FXML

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
        this.context = context;
        System.out.println("Plugin '" + getName() + "' telah diaktifkan.");
    }

    @Override
    public void onDisable() {
        System.out.println("Plugin '" + getName() + "' telah di-nonaktifkan.");
        // Opsional: Bersihkan referensi controller jika perlu
        this.controller = null;
    }

    @Override
    public Optional<Node> getWidget() {
        return Optional.empty();
    }

    public PluginContext getContext() {
        return context;
    }

    @Override
    public Optional<String> getFXMLPath() {
        return Optional.of("/fxml/PluginAnalyticsView.fxml");
    }

    public Node loadFXMLView() throws IOException {
        // Meload fxml
        URL fxmlUrl = getClass().getResource(getFXMLPath().orElseThrow(
                () -> new IllegalStateException("FXML Path not defined for AnalyticsChartPlugin")
        ));

        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Node view = loader.load(); // Memuat FXML dan membuat instance controller secara otomatis

        // Dapatkan controller setelah FXML dimuat
        controller = loader.getController();
        if (controller != null) {
            controller.setPluginContext(context);
        } else {
            System.err.println("Gagal mendapatkan controller untuk PluginAnalyticsView.fxml");
        }
        return view;
    }
}