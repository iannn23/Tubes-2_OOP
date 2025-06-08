package com.labpro.model;

public enum Status { // enum class untuk status
    Menunggu("Menunggu Konfirmasi"),
    Diproses("Diproses"),
    Menunggu_Kurir("Menunggu Kurir"),
    Dikirim("Dikirim"),
    Tiba_Di_Tujuan("Tiba di Tujuan"),
    Gagal("Gagal");

    // atribut untuk deskripsi status dalam bentuk string
    private final String deskripsi;

    Status(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    @Override
    public String toString() {
        return this.deskripsi;
    }
}
