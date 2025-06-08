package com.labpro.datastore;

import java.util.List;
import java.util.stream.Collectors;

import com.labpro.model.Kurir;

public class KurirRepository extends GenericRepository<Kurir> {
    private static String DEFAULT_PATH = "data/kurir.json";

    public KurirRepository(DataAdapter<List<Kurir>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Kurir entity) {
        return entity.getId();
    }

    public List<Kurir> findAllActive() {
    return findAll().stream()
        .filter(k -> !k.isDeleted())
        .collect(Collectors.toList());
    }
}
