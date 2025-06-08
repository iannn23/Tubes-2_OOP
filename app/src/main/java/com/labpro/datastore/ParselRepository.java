package com.labpro.datastore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.labpro.model.Parsel;
import lombok.Getter;

@Getter

public class ParselRepository extends GenericRepository<Parsel> {
    private static final String DEFAULT_PATH = "data/parsel.json";
    private static List<Parsel> parselList;

    public ParselRepository(DataAdapter<List<Parsel>> adapter) {
        super(adapter, DEFAULT_PATH);
        if (parselList == null) {
            try {
                parselList = super.loadAll();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Override
    public List<Parsel> findAll() {
        return new ArrayList<>(parselList);
    }

    public static void setDefaultPath(String path) {
        DEFAULT_PATH = path;
    }

    @Override
    protected String getId(Parsel entity) {
        return entity.getId();
    }

    @Override
    public void save(Parsel parsel) {
        assert parsel != null : "Entity tidak boleh null";
        parselList.add(parsel); // Add to in-memory list first
        try {
            adapter.write(parselList, filePath);
        } catch (IOException e) {
            parselList.remove(parsel); // Rollback in-memory list
            throw new RuntimeException(e);
        }
    }

    @Override
    public void update(Parsel parsel) {
        assert parsel != null : "Entity tidak boleh null";
        String id = getId(parsel);
        assert id != null : "ID entity tidak boleh null";
        try {
            int idx = -1;
            for (int i = 0; i < parselList.size(); i++) {
                if (getId(parselList.get(i)).equals(id)) {
                    idx = i;
                    break;
                }
            }
            assert idx != -1 : "Entity dengan ID " + id + " tidak ditemukan";
            parselList.set(idx, parsel);
            adapter.write(parselList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void delete(String id) {
        assert id != null : "ID tidak boleh null";
        try {
            boolean removed = parselList.removeIf(e -> getId(e).equals(id));
            assert removed : "Entity dengan ID " + id + " tidak ditemukan";
            adapter.write(parselList, filePath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public List<Parsel> getParselList() {
        return new ArrayList<>(parselList);
    }
}
