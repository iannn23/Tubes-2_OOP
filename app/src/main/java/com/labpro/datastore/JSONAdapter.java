package com.labpro.datastore;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;


public class JSONAdapter<T> implements DataAdapter<List<T>> {
    private final ObjectMapper objectMapper;
    private final TypeReference<List<T>> typeRef;

    public JSONAdapter(TypeReference<List<T>> typeRef) {
        assert typeRef != null : "TypeReference tidak boleh null";
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        this.typeRef = typeRef;
    }

    @Override
    public List<T> read(String path) throws IOException {
        assert path != null : "Path tidak boleh null";
        File file = new File(path);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        return objectMapper.readValue(file, typeRef);
    }

    @Override
    public void write(List<T> data, String path) throws IOException {
        assert path != null : "Path tidak boleh null";
        assert data != null : "Data tidak boleh null";
        File file = new File(path);
        objectMapper.writerWithDefaultPrettyPrinter().writeValue(file, data);
    }
}
