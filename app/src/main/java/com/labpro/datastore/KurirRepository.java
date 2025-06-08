package com.labpro.datastore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


import com.labpro.model.Kurir;
import lombok.Getter;

@Getter

public class KurirRepository extends GenericRepository<Kurir> {
    private static final String DEFAULT_PATH = "data/kurir.json";
    private static List<Kurir> kurirList;


    public KurirRepository(DataAdapter<List<Kurir>> adapter) {
        super(adapter, DEFAULT_PATH);
        if (kurirList == null) {
            try {
                kurirList = super.loadAll();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public List<Kurir> findAll() {
        return new ArrayList<>(kurirList);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Kurir entity) {
        return entity.getId();
    }

    @Override
    public void save(Kurir kurir) {
        assert kurir != null : "Entity tidak boleh null";
        kurirList.add(kurir); // Add to in-memory list first
        try {
            adapter.write(kurirList, filePath);
        } catch (IOException e) {
            kurirList.remove(kurir); // Rollback in-memory list
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Kurir kurir) {
        assert kurir != null : "Entity tidak boleh null";
        String id = getId(kurir);
        assert id != null : "ID entity tidak boleh null";
        try {
            int idx = -1;
            for (int i = 0; i < kurirList.size(); i++) {
                if (getId(kurirList.get(i)).equals(id)) {
                    idx = i;
                    break;
                }
            }
            assert idx != -1 : "Entity dengan ID " + id + " tidak ditemukan";
            kurirList.set(idx, kurir);
            adapter.write(kurirList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(String id) {
        assert id != null : "ID tidak boleh null";
        try {
            boolean removed = kurirList.removeIf(e -> getId(e).equals(id));
            assert removed : "Entity dengan ID " + id + " tidak ditemukan";
            adapter.write(kurirList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Kurir> getKurirList() {
        return new ArrayList<>(kurirList);
    }
}
