package com.labpro.model;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

@JsonIgnoreProperties(ignoreUnknown = true)
public class Parsel {

    private String id;
    private int panjangCm; 
    private int lebarCm;  
    private int tinggiCm; 
    private int beratGram;
    private String jenisBarang;
    private String status;

    public Parsel(String id, int panjangCm, int lebarCm, int tinggiCm, int beratGram, String jenisBarang) {
        this.id = id;
        this.panjangCm = panjangCm;
        this.lebarCm = lebarCm;
        this.tinggiCm = tinggiCm;
        this.beratGram = beratGram;
        this.jenisBarang = jenisBarang;
        this.status = "Unregistered";
    }
    public Parsel() { }

    public boolean isRegistered() {
        return !status.equals("Unregistered");
    }

    public String getId() {
        return id;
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

    @Override
    public String toString() {
        return "Parsel{\n" +
            "  idParsel=" + id + "\n" +
            "  dimensi='" + getDimensiFormatted() + "'\n" + 
            "  beratGram=" + beratGram + "\n" +
            "  jenisBarang='" + jenisBarang + "'\n" +
            "  status='" + status + "'\n" +
            "}";
    }
}
