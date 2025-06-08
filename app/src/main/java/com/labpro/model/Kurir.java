package com.labpro.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@JsonIgnoreProperties(ignoreUnknown = true)
public class Kurir {
    private String id;
    private String nama;

    public enum JenisKelamin {
        Male, Female;
    }
    private JenisKelamin jenisKelamin;

    private String fotoPath;
    private LocalDate tanggalLahir;
    private String jenisKendaraan;
    
    private String username;
    private String password;
    private boolean isAdmin;
    private LocalDateTime lastLoginTime;

    // Constructor
    public Kurir(String id,
                 String nama,
                 JenisKelamin jenisKelamin,
                 String fotoPath,
                 LocalDate tanggalLahir,
                 String jenisKendaraan) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID Kurir tidak boleh kosong");
        }
        if (nama == null || nama.length() < 3) {
            throw new IllegalArgumentException("Nama Kurir minimal 3 karakter");
        }
        if (jenisKelamin == null) {
            throw new IllegalArgumentException("Jenis Kelamin tidak boleh null");
        }
        if (fotoPath == null || fotoPath.isEmpty()) {
            throw new IllegalArgumentException("Foto path tidak boleh kosong");
        }
        if (tanggalLahir == null || tanggalLahir.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal Lahir tidak valid");
        }
        if (jenisKendaraan == null || jenisKendaraan.isEmpty()) {
            throw new IllegalArgumentException("Jenis Kendaraan tidak boleh kosong");
        }

        this.id = id;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.fotoPath = fotoPath;
        this.tanggalLahir = tanggalLahir;
        this.jenisKendaraan = jenisKendaraan;
        this.lastLoginTime = null; // Default null, diset saat login
    }

    public Kurir() {}

    // Getter & Setter untuk login tracking
    public LocalDateTime getLastLoginTime() {
        return lastLoginTime;
    }

    public void setLastLoginTime(LocalDateTime lastLoginTime) {
        this.lastLoginTime = lastLoginTime;
    }

    // Method untuk update waktu login
    public void updateLoginTime() {
        this.lastLoginTime = LocalDateTime.now();
    }

    // Existing setters with validation
    public void setId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("ID Kurir tidak boleh kosong");
        }
        this.id = id;
    }

    public void setNama(String nama) {
        if (nama == null || nama.length() < 3) {
            throw new IllegalArgumentException("Nama Kurir minimal 3 karakter");
        }
        this.nama = nama;
    }

    public void setJenisKelamin(JenisKelamin jenisKelamin) {
        if (jenisKelamin == null) {
            throw new IllegalArgumentException("Jenis Kelamin tidak boleh null");
        }
        this.jenisKelamin = jenisKelamin;
    }

    public void setFotoPath(String fotoPath) {
        if (fotoPath == null || fotoPath.isEmpty()) {
            throw new IllegalArgumentException("Foto path tidak boleh kosong");
        }
        this.fotoPath = fotoPath;
    }

    public void setTanggalLahir(LocalDate tanggalLahir) {
        if (tanggalLahir == null || tanggalLahir.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal Lahir tidak valid");
        }
        this.tanggalLahir = tanggalLahir;
    }

    public void setJenisKendaraan(String jenisKendaraan) {
        if (jenisKendaraan == null || jenisKendaraan.isEmpty()) {
            throw new IllegalArgumentException("Jenis Kendaraan tidak boleh kosong");
        }
        this.jenisKendaraan = jenisKendaraan;
    }

    /**
     * Hitung umur kurir berdasarkan tanggal lahir hingga hari ini (tahun penuh).
     */
    public int getUmur() {
        return Period.between(this.tanggalLahir, LocalDate.now()).getYears();
    }

    private boolean isDeleted = false;

    public boolean isDeleted() {
        return isDeleted;
    }      

    public void setDeleted(boolean deleted) {
        this.isDeleted = deleted;
    }

    public String getUsername(){
        return username;
    }

    public String getPassword(){
        return password;
    }

    public boolean isAdmin(){
        return isAdmin;
    }

    public void setAdmin(boolean admin){
        this.isAdmin = admin;
    }


    @Override
    public String toString() {
        return "Kurir{\n" +
            "  id='" + id + "'\n" +
            "  nama='" + nama + "'\n" +
            "  jenisKelamin=" + jenisKelamin + "\n" +
            "  fotoPath='" + fotoPath + "'\n" +
            "  tanggalLahir=" + tanggalLahir + "\n" +
            "  umur=" + getUmur() + " tahun\n" +
            "  jenisKendaraan='" + jenisKendaraan + "'\n" +
            "  lastLoginTime=" + lastLoginTime + "\n" +
            "}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Kurir)) return false;
        Kurir kurir = (Kurir) o;
        return id.equals(kurir.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }
}