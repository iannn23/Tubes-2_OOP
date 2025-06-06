package com.labpro.datastore;

import java.util.List;

import com.labpro.model.Pengiriman;

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    private static final String DEFAULT_PATH = "data/pengiriman.json";

    public PengirimanRepository(DataAdapter<List<Pengiriman>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    @Override
    protected String getId(Pengiriman entity) {
        return entity.getId();
    }
}
