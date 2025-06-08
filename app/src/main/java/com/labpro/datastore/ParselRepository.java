package com.labpro.datastore;

import java.util.List;

import com.labpro.model.Parsel;

public class ParselRepository extends GenericRepository<Parsel> {
    private static String DEFAULT_PATH = "data/parsel.json";

    public ParselRepository(DataAdapter<List<Parsel>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Parsel entity) {
        return entity.getId();
    }
}
