package com.labpro.datastore;

import java.io.File;
import java.util.List;

import com.labpro.model.Pengiriman;

public class PengirimanRepository extends GenericRepository<Pengiriman> {
    private static final String DEFAULT_FILENAME = "pengiriman.json";

    public PengirimanRepository(DataAdapter<List<Pengiriman>> adapter) {
        super(adapter, getDefaultPath());
    }
    
    public PengirimanRepository(DataAdapter<List<Pengiriman>> adapter, String dataLocation, String format) {
        super(adapter, buildPath(dataLocation, format));
    }
    
    private static String getDefaultPath() {
        return "data" + File.separator + DEFAULT_FILENAME;
    }
    
    private static String buildPath(String dataLocation, String format) {
        String extension = "xml".equalsIgnoreCase(format) ? ".xml" : ".json";
        String filename = DEFAULT_FILENAME.replace(".json", extension);
        return dataLocation + File.separator + filename;
    }

    @Override
    protected String getId(Pengiriman entity) {
        return entity.getId();
    }
    
    public void updateDataLocation(String dataLocation, String format) {
        updateFilePath(buildPath(dataLocation, format));
    }
}
