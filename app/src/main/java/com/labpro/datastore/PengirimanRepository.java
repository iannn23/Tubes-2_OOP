package com.labpro.datastore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.Pengiriman;
import lombok.Getter;

@Getter

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    private static final String DEFAULT_PATH = "data/pengiriman.json";
    private static List<Pengiriman> pengirimanList;

    public PengirimanRepository(DataAdapter<List<Pengiriman>> adapter) {
        super(adapter, DEFAULT_PATH);
        if (pengirimanList == null) {
            try {
                pengirimanList = super.loadAll();
            } catch (IOException e) {throw new RuntimeException(e);}
        }
    }

    @Override
    public List<Pengiriman> findAll() {
        return new ArrayList<>(pengirimanList);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Pengiriman entity) {
        return entity.getId();
    }

    @Override
    public void save(Pengiriman pengiriman) {
        assert pengiriman != null : "Entity tidak boleh null";
        pengirimanList.add(pengiriman); // Add to in-memory list first
        try {
            adapter.write(pengirimanList, filePath);
        } catch (IOException e) {
            pengirimanList.remove(pengiriman); // Rollback in-memory list
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Pengiriman pengiriman) {
        assert pengiriman != null : "Entity tidak boleh null";
        String id = getId(pengiriman);
        assert id != null : "ID entity tidak boleh null";
        try {
            int idx = -1;
            for (int i = 0; i < pengirimanList.size(); i++) {
                if (getId(pengirimanList.get(i)).equals(id)) {
                    idx = i;
                    break;
                }
            }
            assert idx != -1 : "Entity dengan ID " + id + " tidak ditemukan";
            pengirimanList.set(idx, pengiriman);
            adapter.write(pengirimanList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(String id) {
        assert id != null : "ID tidak boleh null";
        try {
            boolean removed = pengirimanList.removeIf(e -> getId(e).equals(id));
            assert removed : "Entity dengan ID " + id + " tidak ditemukan";
            adapter.write(pengirimanList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Pengiriman> getPengirimanList() {
        return new ArrayList<>(pengirimanList);
    }
}
