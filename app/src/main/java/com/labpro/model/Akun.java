package com.labpro.model;

import java.util.List;


import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.AkunRepository;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class Akun {
    protected String id;
    protected String username;
    protected String password;
    protected boolean isAdmin;

    // objek akun butuh: isAdmin, id, username, password.
    public Akun() {
        // kosong saja
    }

    protected Akun (
        String id, 
        String username, 
        String password,
        boolean isAdmin
        
    ) 
    {
        this.id = id;
        this.username = username;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    @Override
    public String toString() {
        return "Akun{" +
                "id='" + id + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                ", isAdmin=" + isAdmin +
                '}';
    }

    public boolean login(String username, String password) {
        // Cek from json file.

        return false;
    }

    public boolean validateLogin(String username, String password) {
        DataAdapter<List<Akun>> AkunAdapter =
            new JSONAdapter<>(new TypeReference<List<Akun>>() {});
        AkunRepository AkunRepo = new AkunRepository(AkunAdapter);
        for (Akun akun : AkunRepo.findAll()) {
            if (akun.getUsername().equals(username) && akun.getPassword().equals(password)) {
                return true; // Login valid
            }
        }
        return false; // Login tidak valid
    }
    


}
