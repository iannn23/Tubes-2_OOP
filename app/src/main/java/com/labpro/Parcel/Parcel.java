package com.labpro.Parcel;

public class Parcel {

    private int idParcel;
    private int panjangCm; 
    private int lebarCm;  
    private int tinggiCm; 
    private int beratGram;
    private String jenisBarang;
    private String status;

    public Parcel(int idParcel, int panjangCm, int lebarCm, int tinggiCm, int beratGram, String jenisBarang) {
        this.idParcel = idParcel;
        this.panjangCm = panjangCm;
        this.lebarCm = lebarCm;
        this.tinggiCm = tinggiCm;
        this.beratGram = beratGram;
        this.jenisBarang = jenisBarang;
        this.status = "registered";
    }

    public int getIdParcel() {
        return idParcel;
    }

    public int getPanjangCm() {
        return panjangCm;
    }

    public int getLebarCm() {
        return lebarCm;
    }

    public int getTinggiCm() {
        return tinggiCm;
    }

    public String getDimensiFormatted() {
        return String.format("%dx%dx%d cm", panjangCm, lebarCm, tinggiCm);
    }

    public int getBeratGram() {
        return beratGram;
    }

    public String getJenisBarang() {
        return jenisBarang;
    }

    public String getStatus() {
        return status;
    }

    public void setIdParcel(int idParcel) {
        this.idParcel = idParcel;
    }

    public void setPanjangCm(int panjangCm) {
        if (panjangCm > 0) {
            this.panjangCm = panjangCm;
        } else {
            System.err.println("Panjang harus lebih besar dari 0.");
        }
    }

    public void setLebarCm(int lebarCm) {
        if (lebarCm > 0) {
            this.lebarCm = lebarCm;
        } else {
            System.err.println("Lebar harus lebih besar dari 0.");
        }
    }

    public void setTinggiCm(int tinggiCm) {
        if (tinggiCm > 0) {
            this.tinggiCm = tinggiCm;
        } else {
            System.err.println("Tinggi harus lebih besar dari 0.");
        }
    }

    public void setBeratGram(int beratGram) {
        if (beratGram > 0) {
            this.beratGram = beratGram;
        } else {
            System.err.println("Berat harus lebih besar dari 0.");
        }
    }

    public void setJenisBarang(String jenisBarang) {
        this.jenisBarang = jenisBarang;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Parcel{" +
               "idParcel=" + idParcel +
               ", dimensi='" + getDimensiFormatted() + '\'' + 
               ", beratGram=" + beratGram +
               ", jenisBarang='" + jenisBarang + '\'' +
               ", status='" + status + '\'' +
               '}';
    }
}
