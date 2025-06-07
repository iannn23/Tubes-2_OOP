package com.labpro.model;

import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.AkunRepository;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.exception.LoginException;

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

    public Akun validateLogin(String username, String password) throws LoginException {
        DataAdapter<List<Akun>> AkunAdapter =
            new JSONAdapter<>(new TypeReference<List<Akun>>() {});
        AkunRepository AkunRepo = new AkunRepository(AkunAdapter);
        boolean usernameFound = false;
        boolean passwordFound = false;
        Akun target = null;
        for (Akun akun : AkunRepo.findAll()) {
            if (akun.getUsername().equals(username)) {
                usernameFound = true;
                if (akun.getPassword().equals(password)) {
                    passwordFound = true;
                    target = akun;
                    break;
                }
            }
        }
        // throw exception
        if (usernameFound && !passwordFound) {
            throw new LoginException("Username atau password tidak valid.");
        }

        else if (!usernameFound && !passwordFound || target == null){
            throw new LoginException("username tidak ditemukan.");
        }

        return target;
    }

    public static Akun buatAkun(String id, String username, String password, boolean isAdmin) {
        return new Akun(id, username, password, isAdmin);
    }
}
