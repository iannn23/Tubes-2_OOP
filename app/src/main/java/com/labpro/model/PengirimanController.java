package com.labpro.model;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.PengirimanRepository;


public class PengirimanController {
    private List<Pengiriman> listPengiriman;

    public PengirimanController(){
        listPengiriman = new ArrayList<>();
        DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);
        listPengiriman = pengirimanRepo.findAll();
    }






}
