package com.labpro.datastore;

import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;

import com.labpro.model.Akun;

public class AkunRepository extends GenericRepository<Akun>{
    private static final String DEFAULT_PATH = "data/akun.json";

    public AkunRepository(DataAdapter<List<Akun>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    @Override
    protected String getId(Akun entity) {
        return entity.getId();
    }
}
