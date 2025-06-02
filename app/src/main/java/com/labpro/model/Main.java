package com.labpro.model;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.labpro.datastore.DataAdapter;
import com.labpro.datastore.JSONAdapter;
import com.labpro.datastore.KurirRepository;
import com.labpro.datastore.ParselRepository;
import com.labpro.datastore.PengirimanRepository;
import com.labpro.model.Kurir.JenisKelamin;                  // enum Status (Misalnya Menunggu, Diproses, dll.)

/**
 * Kelas Main di paket com.labpro.model
 * (sesuai dengan MAKEFILE yang mengharuskan MAIN_CLASS = com.labpro.model.Main)
 */
public class Main {
    public static void main(String[] args) throws IOException {
        // -------------------------------------------------
        // 1. UJI KURIR
        // -------------------------------------------------
        DataAdapter<List<Kurir>> kurirAdapter =
            new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
        KurirRepository kurirRepo = new KurirRepository(kurirAdapter);

        // Buat dua objek Kurir sesuai konstruktor Kurir.java
        Kurir k1 = new Kurir(
            "K001",
            "Budi Santoso",
            JenisKelamin.Male,           // enum di Kurir.java
            "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png",       // fotoPath
            LocalDate.of(1990, 5, 10),   // tanggalLahir
            "Motor"                      // jenisKendaraan
        );
        Kurir k2 = new Kurir(
            "K002",
            "Siti Aisyah",
            JenisKelamin.Female,         // enum di Kurir.java
            "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png",                        // fotoPath (kosong)
            LocalDate.of(1992, 8, 20),   // tanggalLahir
            "Mobil"                      // jenisKendaraan
        );
        // Simpan ke file JSON
        kurirRepo.save(k1);
        kurirRepo.save(k2);

        // Tampilkan seluruh Kurir
        System.out.println("=== Daftar Kurir ===");
        List<Kurir> semuaKurir = kurirRepo.findAll();
        semuaKurir.forEach(k -> System.out.println(k.getId() + " • " + k.getNama()));

        // Update data Kurir K002
        k2.setNama("Siti Nurhaliza");
        kurirRepo.update(k2);
        System.out.println("\n--- Setelah update K002 ---");
        kurirRepo.findAll().forEach(k -> System.out.println(k.getId() + " • " + k.getNama()));

        // Hapus K001
        kurirRepo.delete("K001");
        System.out.println("\n--- Setelah delete K001 ---");
        kurirRepo.findAll().forEach(k -> System.out.println(k.getId() + " • " + k.getNama()));

        // -------------------------------------------------
        // 2. UJI PARSEL
        // -------------------------------------------------
        DataAdapter<List<Parsel>> parselAdapter =
            new JSONAdapter<>(new TypeReference<List<Parsel>>() {});
        ParselRepository parselRepo = new ParselRepository(parselAdapter);

        // Buat satu Parsel (konstruktor Parsel sudah bertipe int untuk dimensi dan berat)
        Parsel p1 = new Parsel("P001", 30, 20, 10, 1500, "Elektronik");
        parselRepo.save(p1);

        System.out.println("\n=== Daftar Parsel ===");
        parselRepo.findAll().forEach(p ->
            System.out.println(p.getId() + " • " + p.getJenisBarang() + " • Status: " + p.getStatus()));

        // -------------------------------------------------
        // 3. UJI PENGIRIMAN
        // -------------------------------------------------
        DataAdapter<List<Pengiriman>> pengirimanAdapter =
            new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
        PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);

        // === a) Buat object Pengiriman secara "empty" pakai no-arg constructor ===
        Pengiriman s1 = new Pengiriman();  // gunakan konstruktor tanpa argumen

        // Isi field sesuai setter yang ada di Pengiriman.java
        // 1) Set semua field selain customInfo
        s1.setId("S001");
        s1.setNoResi("SPX00001");
        s1.setTujuan("Jl. Sudirman 123, Jakarta");

        // Karena ini DOMESTIK, set tipe Domestik
        s1.setTipe(Pengiriman.TipePengiriman.Domestik);

        // **JANGAN panggil s1.setCustomInfo(null) sama sekali.**
        // default customInfo-nya sudah null, dan setCustomInfo akan menolak
        // pemanggilan bila tipe != Internasional

        s1.setStatus(Status.Menunggu);
        s1.setTanggalPembuatan(LocalDateTime.now());
        s1.setTanggalDiperbarui(LocalDateTime.now());
        s1.setNamaPengirim("Anton");
        s1.setNoTelpPengirim("081234567890");
        s1.setNamaPenerima("Bima");
        s1.setNoTelpPenerima("089876543210");
        
        // Mulai dengan list parsel kosong (constructor tanpa argumen sudah membuat listParsel = new ArrayList<>())
        // Jika perlu, Anda dapat mengeset ulang atau menaruh list Parsek secara manual:
        // s1.setListParsel(new ArrayList<>()); // sebenarnya ini sudah disiapkan di default constructor

        // Karena DOMESTIK, tidak perlu isi kodePajak atau pathDokumenPajak.
        // (Field tersebut tidak memiliki setter terpisah; saat menggunakan no-arg, 
        //  keduanya default null—cukup aman untuk DOMESTIK.)

        // === b) Tambahkan Parsel p1 ke dalam listParsel pada s1 ===
        s1.getListParsel().add(p1);

        // Jika Anda ingin menyimpan Kode Pajak (untuk Internasional), seharusnya di Pengiriman.java
        // akan ada setter seperti setKodePajak(...) dan setPathDokumenPajak(...).
        // Karena kita tidak menyimpan pajak untuk DOMESTIK, kita biarkan default (null).

        // c) Simpan s1 ke repository / file JSON
        pengirimanRepo.save(s1);

        // d) Tampilkan semua Pengiriman
        System.out.println("\n=== Daftar Pengiriman ===");
        pengirimanRepo.findAll().forEach(pi ->
            System.out.println(
                pi.getId() + " • " +
                pi.getNoResi() + " • " +
                pi.getStatus()
            )
        );
    }
}
