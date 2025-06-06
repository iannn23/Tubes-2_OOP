// package com.labpro.model;

// import java.io.IOException;
// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.List;

// import com.labpro.datastore.DataAdapter;
// import com.labpro.datastore.JSONAdapter;
// import com.labpro.datastore.KurirRepository;
// import com.labpro.datastore.ParselRepository;
// import com.labpro.datastore.PengirimanRepository;
// import com.labpro.model.Kurir.JenisKelamin;

// /**
//  * Kelas Main di paket com.labpro.model
//  * (sesuai dengan MAKEFILE yang mengharuskan MAIN_CLASS = com.labpro.model.Main)
//  */
// public class Main {
//     public static void main(String[] args) throws IOException {
//         // -------------------------------------------------
//         // 1. UJI KURIR
//         // -------------------------------------------------
//         DataAdapter<List<Kurir>> kurirAdapter = new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
//         KurirRepository kurirRepo = new KurirRepository(kurirAdapter);

//         // Buat dua objek Kurir sesuai konstruktor Kurir.java
//         Kurir k1 = new Kurir(
//                 "K001",
//                 "Budi Santoso",
//                 JenisKelamin.Male, // enum di Kurir.java
//                 "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png", // fotoPath
//                 LocalDate.of(1990, 5, 10), // tanggalLahir
//                 "Motor" // jenisKendaraan
//         );
//         Kurir k2 = new Kurir(
//                 "K002",
//                 "Siti Aisyah",
//                 JenisKelamin.Female, // enum di Kurir.java
//                 "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png", // fotoPath
//                                                                                                             // (kosong)
//                 LocalDate.of(1992, 8, 20), // tanggalLahir
//                 "Mobil" // jenisKendaraan
//         );
//         // Simpan ke file JSON
//         kurirRepo.save(k1);
//         kurirRepo.save(k2);

//         // Tampilkan seluruh Kurir
//         System.out.println("=== Daftar Kurir ===");
//         List<Kurir> semuaKurir = kurirRepo.findAll();
//         semuaKurir.forEach(k -> System.out.println(
//                 k.getId() + " • " + k.getNama() + " • " + k.getJenisKelamin() + " • " + k.getJenisKendaraan()));

//         // Update data Kurir K002
//         k2.setNama("Siti Nurhaliza");
//         kurirRepo.update(k2);
//         System.out.println("\n--- Setelah update K002 ---");
//         kurirRepo.findAll().forEach(k -> System.out.println(k.getId() + " • " + k.getNama()));

//         // Hapus K001
//         kurirRepo.delete("K001");
//         System.out.println("\n--- Setelah delete K001 ---");
//         kurirRepo.findAll().forEach(k -> System.out.println(k.getId() + " • " + k.getNama()));

//         // -------------------------------------------------
//         // 2. UJI PARSEL
//         // -------------------------------------------------
//         DataAdapter<List<Parsel>> parselAdapter = new JSONAdapter<>(new TypeReference<List<Parsel>>() {
//         });
//         ParselRepository parselRepo = new ParselRepository(parselAdapter);

//         // Buat satu Parsel (konstruktor Parsel sudah bertipe int untuk dimensi dan
//         // berat)
//         Parsel p1 = new Parsel("P001", 30, 20, 10, 1500, "Elektronik");
//         parselRepo.save(p1);

//         System.out.println("\n=== Daftar Parsel ===");
//         parselRepo.findAll().forEach(
//                 p -> System.out.println(p.getId() + " • " + p.getJenisBarang() + " • Status: " + p.getStatus()));

//         // -------------------------------------------------
//         // 3. UJI PENGIRIMAN
//         // -------------------------------------------------
//         DataAdapter<List<Pengiriman>> pengirimanAdapter = new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {
//         });
//         PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);

//         List<Parsel> daftarParsel = new ArrayList<>();
//         daftarParsel.add(p1); // Tambahkan Parsel p1 ke daftar
//         Pengiriman s1 = new Pengiriman(
//                 "PENG-2025-01", // idPengiriman
//                 "RESI-123456", // noResi
//                 "Bandung, Jawa Barat", // tujuan
//                 Pengiriman.TipePengiriman.Internasional, // tipe
//                 Status.Menunggu, // status awal
//                 LocalDateTime.now(), // tanggalPembuatan
//                 LocalDateTime.now(), // tanggalDiperbarui
//                 "Agus Santoso", // namaPengirim (>= 3 karakter)
//                 "081234567890", // noTelpPengirim (10–15 digit)
//                 "Siti Aminah", // namaPenerima (>= 3 karakter)
//                 "082987654321", // noTelpPenerima (10–15 digit)
//                 daftarParsel, // listParsel
//                 "mama", // kodePajak (kosong untuk domestik)
//                 "meme" // pathDokumenPajak (kosong untuk domestik)
//         );

//         System.out.println(s1.getTipe() + s1.getCustomInfo().getKodePajak());
//         pengirimanRepo.save(s1);

//         List<Pengiriman> semuaPengiriman = pengirimanRepo.findAll();

//         for (Pengiriman pi : semuaPengiriman) {
//             System.out.println(pi.getId() + " • " + pi.getTipe() + " • " + pi.getCustomInfo().getKodePajak());
//         }

//     }
// }