package com.labpro.datastore;

import java.io.IOException;

public interface DataAdapter<T> {

    T read(String path) throws IOException;

    void write(T data, String path) throws IOException;
}