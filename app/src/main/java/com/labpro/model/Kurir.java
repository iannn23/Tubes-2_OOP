package com.labpro.model;

import java.util.ArrayList;
import java.util.List;

public class Kurir {
    private String id;
    private String nama;
    private String noTelp;
    private String email;
    private String jenisKendaraan;
    private boolean tersedia;
    private List<String> daftarPengiriman; // ID pengiriman yang ditangani

    // Constructor
    public Kurir(String id, String nama, String noTelp, String email, String jenisKendaraan) {
        assert id != null && !id.isEmpty() : "ID kurir tidak boleh kosong";
        assert nama != null && !nama.isEmpty() : "Nama kurir tidak boleh kosong";
        assert noTelp != null && noTelp.matches("\\d{10,15}") : "No telp kurir invalid";
        
        this.id = id;
        this.nama = nama;
        this.noTelp = noTelp;
        this.email = email;
        this.jenisKendaraan = jenisKendaraan;
        this.tersedia = true;
        this.daftarPengiriman = new ArrayList<>();
    }

    // Default constructor
    public Kurir() {
        this.id = "";
        this.nama = "";
        this.noTelp = "";
        this.email = "";
        this.jenisKendaraan = "";
        this.tersedia = true;
        this.daftarPengiriman = new ArrayList<>();
    }

    // Getters
    public String getId() { return id; }
    public String getNama() { return nama; }
    public String getNoTelp() { return noTelp; }
    public String getEmail() { return email; }
    public String getJenisKendaraan() { return jenisKendaraan; }
    public boolean isTersedia() { return tersedia; }
    public List<String> getDaftarPengiriman() { return new ArrayList<>(daftarPengiriman); }

    // Setters
    public void setId(String id) {
        assert id != null && !id.isEmpty() : "ID kurir tidak boleh kosong";
        this.id = id;
    }

    public void setNama(String nama) {
        assert nama != null && !nama.isEmpty() : "Nama kurir tidak boleh kosong";
        this.nama = nama;
    }

    public void setNoTelp(String noTelp) {
        assert noTelp != null && noTelp.matches("\\d{10,15}") : "No telp kurir invalid";
        this.noTelp = noTelp;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setJenisKendaraan(String jenisKendaraan) {
        this.jenisKendaraan = jenisKendaraan;
    }

    public void setTersedia(boolean tersedia) {
        this.tersedia = tersedia;
    }

    // Methods untuk mengelola pengiriman
    public void ambilPengiriman(String idPengiriman) {
        assert idPengiriman != null && !idPengiriman.isEmpty() : "ID pengiriman invalid";
        if (!daftarPengiriman.contains(idPengiriman)) {
            daftarPengiriman.add(idPengiriman);
            this.tersedia = false;
        }
    }

    public void selesaiPengiriman(String idPengiriman) {
        daftarPengiriman.remove(idPengiriman);
        if (daftarPengiriman.isEmpty()) {
            this.tersedia = true;
        }
    }

    @Override
    public String toString() {
        return String.format("Kurir{id='%s', nama='%s', noTelp='%s', email='%s', jenisKendaraan='%s', tersedia=%s, jumlahPengiriman=%d}",
                id, nama, noTelp, email, jenisKendaraan, tersedia, daftarPengiriman.size());
    }
}