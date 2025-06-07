package com.labpro.datastore;

import java.util.List;
import java.util.stream.Collectors;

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

    // public void softDelete(String id) {
    //     List<Kurir> all = findAll();
    //     for (Kurir k : all) {
    //         if (k.getId().equals(id)) {
    //             k.setDeleted(true);
    //             break;
    //         }
    //     }
    //     saveAll(all);
    // }

    public List<Kurir> findAllActive() {
        return findAll().stream()
            .filter(k -> !k.isDeleted())
            .collect(Collectors.toList());
    }
}
