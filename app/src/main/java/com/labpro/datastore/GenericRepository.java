package com.labpro.datastore;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public abstract class GenericRepository<T> implements Repository<T> {
    protected final DataAdapter<List<T>> adapter;
    protected String filePath;

    public GenericRepository(DataAdapter<List<T>> adapter, String filePath) {
        assert adapter != null : "Adapter tidak boleh null";
        assert filePath != null : "File path tidak boleh null";
        this.adapter = adapter;
        this.filePath = filePath;
    }
    
    public void updateFilePath(String newPath) {
        assert newPath != null : "New path tidak boleh null";
        this.filePath = newPath;
    }
    
    public String getFilePath() {
        return filePath;
    }

    @Override
    public void save(T entity) {
        assert entity != null : "Entity tidak boleh null";
        try {
            List<T> all = loadAll();
            all.add(entity);
            adapter.write(all, filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error saving entity: " + e.getMessage(), e);
        }
    }

    @Override
    public T findById(String id) {
        assert id != null : "ID tidak boleh null";
        try {
            return loadAll().stream()
                .filter(e -> getId(e).equals(id))
                .findFirst()
                .orElse(null);
        } catch (IOException e) {
            throw new RuntimeException("Error finding entity by ID: " + e.getMessage(), e);
        }
    }

    @Override
    public List<T> findAll() {
        try {
            return loadAll();
        } catch (IOException e) {
            throw new RuntimeException("Error loading all entities: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(T entity) {
        assert entity != null : "Entity tidak boleh null";
        String id = getId(entity);
        assert id != null : "ID entity tidak boleh null";
        try {
            List<T> all = loadAll();
            int idx = -1;
            for (int i = 0; i < all.size(); i++) {
                if (getId(all.get(i)).equals(id)) {
                    idx = i;
                    break;
                }
            }
            assert idx != -1 : "Entity dengan ID " + id + " tidak ditemukan";
            all.set(idx, entity);
            adapter.write(all, filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error updating entity: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(String id) {
        assert id != null : "ID tidak boleh null";
        try {
            List<T> all = loadAll();
            boolean removed = all.removeIf(e -> getId(e).equals(id));
            assert removed : "Entity dengan ID " + id + " tidak ditemukan";
            adapter.write(all, filePath);
        } catch (IOException e) {
            throw new RuntimeException("Error deleting entity: " + e.getMessage(), e);
        }
    }

    private List<T> loadAll() throws IOException {
        List<T> all = adapter.read(filePath);
        return all != null ? all : new ArrayList<>();
    }

    protected abstract String getId(T entity);
}