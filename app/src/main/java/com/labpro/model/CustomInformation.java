package com.labpro.model;

public class CustomInformation {
    private String kodePajak;
    private String pathDokumenPajak;

    public CustomInformation(String kodePajak, String pathDokumenPajak) {
        if (kodePajak == null || kodePajak.isEmpty()) {
            throw new IllegalArgumentException("Kode pajak tidak boleh kosong");
        }
        if (pathDokumenPajak == null || pathDokumenPajak.isEmpty()) {
            throw new IllegalArgumentException("Path dokumen pajak tidak boleh kosong");
        }
        this.kodePajak = kodePajak;
        this.pathDokumenPajak = pathDokumenPajak;
    }

    // setter & getter
    public void setKodePajak(String KP) {
        if (kodePajak == null || kodePajak.isEmpty()) {
            throw new IllegalArgumentException("Kode pajak tidak boleh kosong");
        }
        kodePajak = KP;
    }

    public String getKodePajak() {
        return kodePajak;
    }

    public void setPathDokumenPajak(String pathDoc) {
        if (pathDokumenPajak == null || pathDokumenPajak.isEmpty()) {
            throw new IllegalArgumentException("Path dokumen pajak tidak boleh kosong");
        }
        pathDokumenPajak = pathDoc;
    }

    public String getPathDokumenPajak() {
        return pathDokumenPajak;
    }

    @Override
    public String toString() {
        return "CustomInformation{" +
                "kodePajak='" + kodePajak + '\'' +
                ", pathDokumenPajak='" + pathDokumenPajak + '\'' +
                '}';
    }
}