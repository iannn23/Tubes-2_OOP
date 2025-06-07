package com.labpro.plugin;

import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.ParselRepository;
import com.labpro.datastore.PengirimanRepository;
import javafx.stage.Stage;

import lombok.Getter;

@Getter

public class PluginContext {
    private final Stage primaryStage;
    private final PengirimanRepository pengirimanRepository;
    private final KurirRepository kurirRepository;
    private final ParselRepository parselRepository;

    public PluginContext(Stage primaryStage, PengirimanRepository pengirimanRepository, KurirRepository kurirRepository, ParselRepository parselRepository) {
        this.pengirimanRepository = pengirimanRepository;
        this.kurirRepository = kurirRepository;
        this.parselRepository = parselRepository;
        this.primaryStage = primaryStage;
    }

}
