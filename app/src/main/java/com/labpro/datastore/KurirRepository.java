package com.labpro.datastore;

import java.util.List;

import com.labpro.model.Kurir;

public class KurirRepository extends GenericRepository<Kurir> {
    private static final String DEFAULT_PATH = "data/kurir.json";

    public KurirRepository(DataAdapter<List<Kurir>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    @Override
    protected String getId(Kurir entity) {
        return entity.getId();
    }
}
