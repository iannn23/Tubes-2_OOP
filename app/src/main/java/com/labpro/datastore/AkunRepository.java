package com.labpro.datastore;

import java.util.List;

import com.labpro.model.Akun;

public class AkunRepository extends GenericRepository<Akun>{
    private static String DEFAULT_PATH = "data/akun.json";

    public AkunRepository(DataAdapter<List<Akun>> adapter) {
        super(adapter, DEFAULT_PATH);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Akun entity) {
        return entity.getId();
    }

    public Akun findByUsername(String username) {
    for (Akun a : findAll()) {
        if (a.getUsername().equals(username)) {
            return a;
        }
    }
        return null;
    }
}
