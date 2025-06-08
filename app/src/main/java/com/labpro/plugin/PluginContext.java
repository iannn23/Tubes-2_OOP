package com.labpro.plugin;

import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.ParselRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Pengiriman;
import com.labpro.model.Kurir;
import com.labpro.model.Parsel;

import java.util.List;
import javafx.stage.Stage;

import lombok.Getter;

@Getter

public class PluginContext {
    private final Stage primaryStage;
    private List<Pengiriman> pengirimanList;
    private List<Kurir> kurirList;
    private List<Parsel> parselList;

    public PluginContext(Stage primaryStage, 
                         List<Pengiriman> pengirimanList,
                         List<Kurir> kurirList,
                         List<Parsel> parselList) {
        this.primaryStage = primaryStage;
        this.pengirimanList = pengirimanList;
        this.kurirList = kurirList;
        this.parselList = parselList;

    }

}
