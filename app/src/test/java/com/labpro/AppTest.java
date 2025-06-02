// package com.labpro;

// import java.io.IOException;
// import java.time.LocalDate;
// import java.time.LocalDateTime;
// import java.util.ArrayList;
// import java.util.List;

// import static org.junit.jupiter.api.Assertions.assertNotNull;
// import org.junit.jupiter.api.Test;

// import com.fasterxml.jackson.core.type.TypeReference;
// import com.labpro.datastore.DataAdapter;
// import com.labpro.datastore.JSONAdapter;
// import com.labpro.datastore.KurirRepository;
// import com.labpro.datastore.ParselRepository;
// import com.labpro.datastore.PengirimanRepository;
// import com.labpro.model.CustomInformation;
// import com.labpro.model.Kurir;
// import com.labpro.model.Kurir.JenisKelamin;
// import com.labpro.model.Parsel;
// import com.labpro.model.Pengiriman;
// import com.labpro.model.Status;

// class AppTest {

//     /**
//      * Berikut kita menyalin seluruh isi dari Main.main(...) (:contentReference[oaicite:0]{index=0}),
//      * lalu menaruhnya dalam sebuah @Test. 
//      */
//     @Test
//     void testMainLogic() throws IOException {
//         // -------------------------------------------------
//         // 1. UJI KURIR
//         // -------------------------------------------------
//         DataAdapter<List<Kurir>> kurirAdapter =
//             new JSONAdapter<>(new TypeReference<List<Kurir>>() {});
//         KurirRepository kurirRepo = new KurirRepository(kurirAdapter);

//         // Buat dua objek Kurir sesuai konstruktor Kurir.java
//         Kurir k1 = new Kurir(
//             "K001",
//             "Budi Santoso",
//             JenisKelamin.Male,                                           // enum di Kurir.java
//             "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png", // fotoPath
//             LocalDate.of(1990, 5, 10),                                   // tanggalLahir
//             "Motor"                                                      // jenisKendaraan
//         );
//         Kurir k2 = new Kurir(
//             "K002",
//             "Siti Aisyah",
//             JenisKelamin.Female,                                         // enum di Kurir.java
//             "/Users/jonathankenanbudianto/Documents/screenshots/Screenshot 2025-06-02 at 11.22.29.png", // fotoPath
//             LocalDate.of(1992, 8, 20),                                   // tanggalLahir
//             "Mobil"                                                      // jenisKendaraan
//         );
//         // Simpan ke file JSON
//         kurirRepo.save(k1);
//         kurirRepo.save(k2);

//         // Pastikan repo tidak null dan entri berhasil ditambahkan
//         List<Kurir> semuaKurir = kurirRepo.findAll();
//         assertNotNull(semuaKurir, "Daftar kurir seharusnya tidak null");

//         // Update data Kurir K002
//         k2.setNama("Siti Nurhaliza");
//         kurirRepo.update(k2);

//         // Hapus K001 (soft delete jika Anda sudah menambahkan flag deleted; 
//         // jika belum, maka akan benar-benar menghapus entri dengan ID "K001")
//         kurirRepo.delete("K001");

//         // -------------------------------------------------
//         // 2. UJI PARSEL
//         // -------------------------------------------------
//         DataAdapter<List<Parsel>> parselAdapter =
//             new JSONAdapter<>(new TypeReference<List<Parsel>>() {});
//         ParselRepository parselRepo = new ParselRepository(parselAdapter);

//         // Buat satu Parsel (konstruktor Parsel sudah bertipe int untuk dimensi dan berat)
//         Parsel p1 = new Parsel("P001", 30, 20, 10, 1500, "Elektronik");
//         parselRepo.save(p1);

//         List<Parsel> semuaParsel = parselRepo.findAll();
//         assertNotNull(semuaParsel, "Daftar parsel seharusnya tidak null");

//         // -------------------------------------------------
//         // 3. UJI PENGIRIMAN
//         // -------------------------------------------------
//         DataAdapter<List<Pengiriman>> pengirimanAdapter =
//             new JSONAdapter<>(new TypeReference<List<Pengiriman>>() {});
//         PengirimanRepository pengirimanRepo = new PengirimanRepository(pengirimanAdapter);

//         // === a) Buat object Pengiriman secara "empty" pakai no-arg constructor ===
//         Pengiriman s1 = new Pengiriman();  // gunakan konstruktor tanpa argumen

//         // Isi field sesuai setter yang ada di Pengiriman.java
//         s1.setId("S001");
//         s1.setNoResi("SPX00001");
//         s1.setTujuan("Jl. Sudirman 123, Jakarta");

//         // Karena ini DOMESTIK, set tipe Domestik
//         s1.setTipe(Pengiriman.TipePengiriman.Domestik);

//         // **Catatan**: jangan memanggil setCustomInfo(null) karena default-nya sudah null
//         // dan constructor no-arg di Pengiriman.java melarang setCustomInfo jika tipe != Internasional.

//         // Atur status dan tanggal
//         s1.setStatus(Status.Menunggu);
//         s1.setTanggalPembuatan(LocalDateTime.now());
//         s1.setTanggalDiperbarui(LocalDateTime.now());

//         // Nama + noTelp pengirim & penerima
//         s1.setNamaPengirim("Rian Teguh");
//         s1.setNoTelpPengirim("081234567890");
//         s1.setNamaPenerima("Dwi Kartika");
//         s1.setNoTelpPenerima("082111222333");

//         // Buat list parsel untuk dikaitkan (kita pakai satu parsel p1)
//         List<Parsel> daftarDom = new ArrayList<>();
//         daftarDom.add(p1);
//         s1.setListParsel(daftarDom);
//         s1.setCustomInfo(null); // Karena ini Domestik, customInfo = null

//         // Karena ini Domestik, kodePajak dan pathDokumen = ""

//         // Simpan Pengiriman Domestik
//         pengirimanRepo.save(s1);

//         List<Pengiriman> semuaPengiriman = pengirimanRepo.findAll();
//         assertNotNull(semuaPengiriman, "Daftar pengiriman seharusnya tidak null");

//         // === b) Buat Pengiriman Internasional ===
//         CustomInformation ci = new CustomInformation("PJK-INT-01", "/dokumen/pajak/intl-01.pdf");
//         List<Parsel> daftarIntl = new ArrayList<>();
//         daftarIntl.add(new Parsel("PAR-010", 50, 30, 20, 5000, "Elektronik"));
//         daftarIntl.add(new Parsel("PAR-011", 40, 25, 15, 3000, "Pakaian"));

//         Pengiriman pInt = new Pengiriman(
//             "PENG-002",
//             "RESI-0002",
//             "Tokyo, Jepang",
//             Pengiriman.TipePengiriman.Internasional,
//             ci,                                 // customInfo
//             Status.Menunggu,
//             LocalDateTime.now(),
//             LocalDateTime.now(),
//             "Andi Wijaya",
//             "081987654321",
//             "Yuki Tanaka",
//             "+811234567890",
//             daftarIntl,
//             "PJK-INT-01",                       // kodePajak non-empty
//             "/dokumen/pajak/intl-01.pdf"        // pathDokumenPajak non-empty
//         );
//         pengirimanRepo.save(pInt);

//         List<Pengiriman> listAfterIntl = pengirimanRepo.findAll();
//         assertNotNull(listAfterIntl, "Daftar pengiriman setelah Internasional seharusnya tidak null");
//     }
// }
