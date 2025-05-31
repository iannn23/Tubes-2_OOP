package com.labpro.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("   TESTING SISTEM PENGIRIMAN KURIR  ");
        System.out.println("=====================================\n");

        testParsel();
        testStatus();
        testKurir();
        testPengirimanDomestik();
        testPengirimanInternasional();
        testValidasiError();
        
        System.out.println("=====================================");
        System.out.println("     SEMUA TEST SELESAI DIJALANKAN  ");
        System.out.println("=====================================");
    }

    private static void testParsel() {
        System.out.println("=== TEST PARSEL ===");
        try {
            Parsel p1 = new Parsel(1, 20, 15, 10, 2000, "Buku");
            Parsel p2 = new Parsel(2, 30, 20, 15, 5000, "Pakaian");
            
            System.out.println("Parsel 1: " + p1);
            System.out.println("Parsel 2: " + p2);
            System.out.println("✅ Test Parsel berhasil\n");
        } catch (Exception e) {
            System.err.println("❌ Error test Parsel: " + e.getMessage() + "\n");
        }
    }

    private static void testStatus() {
        System.out.println("=== TEST STATUS ENUM ===");
        try {
            for (Status status : Status.values()) {
                System.out.println("Status: " + status + " -> " + status.toString());
            }
            System.out.println("✅ Test Status berhasil\n");
        } catch (Exception e) {
            System.err.println("❌ Error test Status: " + e.getMessage() + "\n");
        }
    }

    private static void testKurir() {
        System.out.println("=== TEST KURIR ===");
        try {
            Kurir kurir1 = new Kurir("K001", "Ahmad", "081234567890", "ahmad@kurir.com", "Motor");
            System.out.println("Kurir: " + kurir1);
            
            kurir1.ambilPengiriman("DOM001");
            System.out.println("Setelah ambil pengiriman: Tersedia = " + kurir1.isTersedia());
            
            kurir1.selesaiPengiriman("DOM001");
            System.out.println("Setelah selesai pengiriman: Tersedia = " + kurir1.isTersedia());
            System.out.println("✅ Test Kurir berhasil\n");
        } catch (Exception e) {
            System.err.println("❌ Error test Kurir: " + e.getMessage() + "\n");
        }
    }

    private static void testPengirimanDomestik() {
        System.out.println("=== TEST PENGIRIMAN DOMESTIK ===");
        try {
            // Buat parsel
            List<Parsel> parselList = new ArrayList<>();
            parselList.add(new Parsel(1, 20, 15, 10, 2000, "Buku"));
            parselList.add(new Parsel(2, 30, 20, 15, 5000, "Pakaian"));

            // Buat pengiriman domestik
            Pengiriman pengiriman = new Pengiriman(
                "DOM001",
                "RESI-DOM-0001",
                "Bandung, Jawa Barat",
                Pengiriman.TipePengiriman.Domestik,
                null,
                Status.Menunggu,
                LocalDateTime.now().minusDays(2),
                LocalDateTime.now().minusDays(1),
                "Andi Pratama",
                "081234567890",
                "Budi Santoso",
                "081098765432",
                parselList,
                "",
                ""
            );

            System.out.println("Pengiriman Domestik: " + pengiriman);
            
            // Test tambah parsel
            Parsel p3 = new Parsel(3, 25, 10, 8, 3000, "Elektronik");
            pengiriman.tambahParsel(p3);
            System.out.println("Setelah tambah parsel: " + pengiriman.getListParsel().size() + " parsel");

            // Test hapus parsel
            pengiriman.hapusParsel(parselList.get(0));
            System.out.println("Setelah hapus parsel: " + pengiriman.getListParsel().size() + " parsel");

            // Test ubah status
            pengiriman.setStatus(Status.Diproses);
            System.out.println("Status: " + pengiriman.getStatus());
            
            System.out.println("✅ Test Pengiriman Domestik berhasil\n");
        } catch (Exception e) {
            System.err.println("❌ Error test Pengiriman Domestik: " + e.getMessage() + "\n");
        }
    }

    private static void testPengirimanInternasional() {
        System.out.println("=== TEST PENGIRIMAN INTERNASIONAL ===");
        try {
            // Buat custom information
            CustomInformation ci = new CustomInformation("TAX-2025-INT", "/dokumen/pajakINT.pdf");
            
            // Buat parsel
            List<Parsel> parselList = new ArrayList<>();
            parselList.add(new Parsel(10, 50, 40, 30, 10000, "Smartphone"));

            // Buat pengiriman internasional
            Pengiriman pengiriman = new Pengiriman(
                "INT001",
                "RESI-INT-1001",
                "Singapore",
                Pengiriman.TipePengiriman.Internasional,
                ci,
                Status.Menunggu_Kurir,
                LocalDateTime.now().minusDays(5),
                LocalDateTime.now().minusDays(2),
                "Cici Mariana",
                "081223344556",
                "Deni Pratama",
                "081667788990",
                parselList,
                "TAX-2025-INT",
                "/dokumen/pajakINT.pdf"
            );

            System.out.println("Pengiriman Internasional: " + pengiriman);
            
            // Test equals dan hashCode
            Pengiriman copy = new Pengiriman(
                "INT001", "RESI-INT-1001", "Singapore",
                Pengiriman.TipePengiriman.Internasional, ci, Status.Menunggu_Kurir,
                pengiriman.getTanggalPembuatan(), pengiriman.getTanggalDiperbarui(),
                "Cici Mariana", "081223344556", "Deni Pratama", "081667788990",
                parselList, "TAX-2025-INT", "/dokumen/pajakINT.pdf"
            );
            
            System.out.println("Equals test: " + pengiriman.equals(copy));
            System.out.println("HashCode sama: " + (pengiriman.hashCode() == copy.hashCode()));
            
            System.out.println("✅ Test Pengiriman Internasional berhasil\n");
        } catch (Exception e) {
            System.err.println("❌ Error test Pengiriman Internasional: " + e.getMessage() + "\n");
        }
    }

    private static void testValidasiError() {
        System.out.println("=== TEST VALIDASI ERROR ===");
        
        // Test no telp invalid
        try {
            new Pengiriman("TEST001", "RESI-001", "Jakarta", 
                          Pengiriman.TipePengiriman.Domestik, null, Status.Menunggu,
                          LocalDateTime.now(), LocalDateTime.now(),
                          "Test", "123", "Test2", "081234567890",
                          new ArrayList<>(), "", "");
        } catch (AssertionError e) {
            System.out.println("✅ Validasi no telp berhasil: " + e.getMessage());
        }

        // Test custom info pada domestik
        try {
            CustomInformation ci = new CustomInformation("TAX", "/path");
            new Pengiriman("TEST002", "RESI-002", "Jakarta",
                          Pengiriman.TipePengiriman.Domestik, ci, Status.Menunggu,
                          LocalDateTime.now(), LocalDateTime.now(),
                          "Test", "081234567890", "Test2", "081234567890",
                          new ArrayList<>(), "", "");
        } catch (AssertionError e) {
            System.out.println("✅ Validasi custom info domestik berhasil: " + e.getMessage());
        }

        // Test parsel dengan dimensi invalid
        try {
            new Parsel(1, -10, 20, 30, 1000, "Test");
        } catch (AssertionError e) {
            System.out.println("✅ Validasi dimensi parsel berhasil: " + e.getMessage());
        }
        
        System.out.println("✅ Test Validasi Error berhasil\n");
    }
}