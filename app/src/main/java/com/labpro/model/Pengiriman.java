package com.labpro.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Pengiriman {
    private String id;
    private String noResi;
    private String tujuan;

    public enum TipePengiriman {Domestik, Internasional}
    private TipePengiriman tipe;
    private CustomInformation customInfo;

    private Status status;
    private LocalDateTime tanggalPembuatan;
    private LocalDateTime tanggalDiperbarui;
    private String namaPengirim;
    private String noTelpPengirim;
    private String namaPenerima;
    private String noTelpPenerima;
    private List<Parsel> listParsel = new ArrayList<>();

    // Constructor
    public Pengiriman(String idPengiriman,
               String noResi,
               String tujuan,
               TipePengiriman tipe,
               Status status,
               LocalDateTime tanggalPembuatan,
               LocalDateTime tanggalDiperbarui,
               String namaPengirim,
               String noTelpPengirim,
               String namaPenerima,
               String noTelpPenerima,
               List<Parsel> listParsel,
               String kodePajak, // bisa empty
               String pathDokumenPajak) // <-- bia empty
    {
        // Validasi dasar
        assert idPengiriman != null && !idPengiriman.isEmpty() : "ID Pengiriman tidak boleh kosong";
        assert noResi != null && !noResi.isEmpty() : "No Resi tidak boleh kosong";
        assert tipe == TipePengiriman.Domestik || tipe == TipePengiriman.Internasional : "Tipe pengiriman invalid";
        assert tujuan != null && !tujuan.isEmpty() : "Tujuan tidak boleh kosong";
        assert namaPengirim != null : "Nama pengirim tidak boleh null";
        assert noTelpPengirim != null && noTelpPengirim.matches("\\d{10,15}"): "No telp pengirim invalid";
        assert namaPenerima != null : "Nama penerima tidak boleh null";
        assert noTelpPenerima != null && noTelpPenerima.matches("\\d{10,15}"): "No telp penerima invalid";

        // Jika Internasional, customInfo dan kode/pathe dokumen pajak wajib valid
        if (tipe == TipePengiriman.Internasional) {
            assert kodePajak != null && !kodePajak.isEmpty() : "Kode pajak invalid";
            assert pathDokumenPajak != null && !pathDokumenPajak.isEmpty() : "Dokumen pajak invalid";
        } else {
            // Domestik: pastikan customInfo null
            assert customInfo == null : "CustomInformation hanya untuk Internasional";
        }
        this.id = idPengiriman;
        this.noResi = noResi;
        this.tujuan = tujuan;
        this.tipe = tipe;
        this.status = status;
        this.tanggalPembuatan = tanggalPembuatan;
        this.tanggalDiperbarui = tanggalDiperbarui;
        this.namaPengirim = namaPengirim;
        this.noTelpPengirim = noTelpPengirim;
        this.namaPenerima = namaPenerima;
        this.noTelpPenerima = noTelpPenerima;
        this.listParsel = (listParsel != null) ? listParsel : new ArrayList<>();
        if (this.tipe == TipePengiriman.Domestik) {
            this.customInfo = null;
        }
        else {
            this.customInfo = new CustomInformation(kodePajak, pathDokumenPajak);
        }
    }

    public Pengiriman() {
        // Inisialisasi default
        this.id = "";
        this.noResi = "";
        this.tujuan = "";
        this.tipe = TipePengiriman.Domestik;
        this.customInfo = null;
        this.status = Status.Menunggu;
        this.tanggalPembuatan = LocalDateTime.now();
        this.tanggalDiperbarui = LocalDateTime.now();
        this.namaPengirim = "";
        this.noTelpPengirim = "";
        this.namaPenerima = "";
        this.noTelpPenerima = "";
        this.listParsel = new ArrayList<>();
    }

    // Getter & Setter

    public void setId(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }
    
    public String getNoResi() {
        return noResi;
    }

    public void setNoResi(String noResi) {
        if (noResi == null || noResi.isEmpty()) {
            throw new IllegalArgumentException("No Resi tidak boleh kosong");
        }
        this.noResi = noResi;
    }

    public String getTujuan() {
        return tujuan;
    }

    public void setTujuan(String tujuan) {
        if (tujuan == null || tujuan.isEmpty()) {
            throw new IllegalArgumentException("Tujuan tidak boleh kosong");
        }
        this.tujuan = tujuan;
    }

    public TipePengiriman getTipe() {
        return tipe;
    }

    public void setTipe(TipePengiriman tipe) {
        if (tipe == null) {
            throw new IllegalArgumentException("Tipe tidak boleh null");
        }
        this.tipe = tipe;
        // Jika berubah menjadi Domestik, hapus customInfo
        if (tipe == TipePengiriman.Domestik) {
            this.customInfo = null;
        }

        if (tipe == TipePengiriman.Internasional && this.customInfo == null) {
            CustomInformation defaultCustomInfo = new CustomInformation("-", "-");
            this.customInfo = defaultCustomInfo; // Set default CustomInformation jika Internasional
        }
    }

    public CustomInformation getCustomInfo() {
        return customInfo;
    }

    public void setCustomInfo(CustomInformation customInfo) {
        this.customInfo = customInfo;
    }

    public void validateCustomInfo() {
        if (this.tipe == TipePengiriman.Domestik && this.customInfo != null) {
            throw new IllegalStateException("CustomInformation tidak boleh ada untuk pengiriman Domestik");
        }
        if (this.tipe == TipePengiriman.Internasional && this.customInfo == null) {
            throw new IllegalStateException("CustomInformation wajib untuk pengiriman Internasional");
        }
    }

    // public void setCustomInfo(CustomInformation customInfo) {
    //     if (this.tipe == null) {
    //         this.customInfo = customInfo;
    //         return;
    //     }
    //     if (this.tipe == TipePengiriman.Internasional) {
    //         this.customInfo = customInfo;
    //     }
    // }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        if (status == null) {
            throw new IllegalArgumentException("Status tidak boleh null");
        }
        this.status = status;
    }

    public LocalDateTime getTanggalPembuatan() {
        return tanggalPembuatan;
    }

    public void setTanggalPembuatan(LocalDateTime tanggalPembuatan) {
        if (tanggalPembuatan == null) {
            throw new IllegalArgumentException("Tanggal Pembuatan tidak boleh null");
        }
        this.tanggalPembuatan = tanggalPembuatan;
    }

    public LocalDateTime getTanggalDiperbarui() {
        return tanggalDiperbarui;
    }

    public void setTanggalDiperbarui(LocalDateTime tanggalDiperbarui) {
        if (tanggalDiperbarui == null) {
            throw new IllegalArgumentException("Tanggal Diperbarui tidak boleh null");
        }
        this.tanggalDiperbarui = tanggalDiperbarui;
    }

    public String getNamaPengirim() {
        return namaPengirim;
    }

    public void setNamaPengirim(String namaPengirim) {
        if (namaPengirim == null || namaPengirim.length() < 3) {
            throw new IllegalArgumentException("Nama pengirim invalid");
        }
        this.namaPengirim = namaPengirim;
    }

    public String getNoTelpPengirim() {
        return noTelpPengirim;
    }

    public void setNoTelpPengirim(String noTelpPengirim) {
        if (noTelpPengirim == null || !noTelpPengirim.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("No telp pengirim invalid (10–15 digit)");
        }
        this.noTelpPengirim = noTelpPengirim;
    }

    public String getNamaPenerima() {
        return namaPenerima;
    }

    public void setNamaPenerima(String namaPenerima) {
        if (namaPenerima == null) {
            throw new IllegalArgumentException("Nama penerima invalid");
        }
        this.namaPenerima = namaPenerima;
    }

    public String getNoTelpPenerima() {
        return noTelpPenerima;
    }

    public void setNoTelpPenerima(String noTelpPenerima) {
        if (noTelpPenerima == null || !noTelpPenerima.matches("\\d{10,15}")) {
            throw new IllegalArgumentException("No telp penerima invalid (10–15 digit)");
        }
        this.noTelpPenerima = noTelpPenerima;
    }

    public List<Parsel> getListParsel() {
        return listParsel;
    }

    public void setListParsel(List<Parsel> listParsel) {
        if (listParsel == null) {
            throw new IllegalArgumentException("ListParsel tidak boleh null");
        }
        this.listParsel = listParsel;
    }

    // Metode tambahan untuk menambah/mengurangi parsel dalam list parsel
    public void tambahParsel(Parsel p) {
        if (p == null) {
            throw new IllegalArgumentException("Parsel tidak boleh null");
        }
        this.listParsel.add(p);
    }

    public void hapusParsel(Parsel p) {
        if (p == null) {
            throw new IllegalArgumentException("Parsel tidak boleh null");
        }
        this.listParsel.remove(p);
    }

    // metode toString()
    @Override
    public String toString() {
        return "Pengiriman{\n" +
                "  id='" + id + "'\n" +
                "  noResi='" + noResi + "'\n" +
                "  tujuan='" + tujuan + "'\n" +
                "  tipe=" + tipe + "\n" +
                "  customInfo=" + customInfo + "\n" +
                "  status=" + status + "\n" +
                "  tanggalPembuatan=" + tanggalPembuatan + "\n" +
                "  tanggalDiperbarui=" + tanggalDiperbarui + "\n" +
                "  namaPengirim='" + namaPengirim + "'\n" +
                "  noTelpPengirim='" + noTelpPengirim + "'\n" +
                "  namaPenerima='" + namaPenerima + "'\n" +
                "  noTelpPenerima='" + noTelpPenerima + "'\n" +
                "  listParsel=" + listParsel + "\n" +
                "}";
    }

    // metode equals
    @Override 
    public boolean equals(Object o) {
        if (this == o) return true; // cek berdasarkan reference
        if (!(o instanceof Pengiriman)) return false; // cek berdasarkan instance
        Pengiriman that = (Pengiriman) o; // casting
        return Objects.equals(id, that.id); // cek berdasarkan id pengiriman
    }

    // hash dgn id
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

}
