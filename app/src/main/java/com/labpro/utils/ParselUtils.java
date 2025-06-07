package com.labpro.utils;

import com.labpro.model.Parsel;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ParselUtils {

    // Pattern untuk validasi ID Parsel
    private static final Pattern ID_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");
    
    // Konstanta untuk batas maksimal dimensi dan berat
    public static final int MAX_DIMENSI_CM = 200;
    public static final int MAX_BERAT_GRAM = 50000; 
    public static final int MIN_DIMENSI_CM = 1;
    public static final int MIN_BERAT_GRAM = 1;

    /**
     * Validasi ID Parsel
     */
    public static boolean validasiIdParsel(String id) {
        if (id == null || id.trim().isEmpty()) {
            return false;
        }
        return ID_PATTERN.matcher(id.trim()).matches() && id.trim().length() >= 3;
    }

    /**
     * Validasi dimensi parsel
     */
    public static boolean validasiDimensi(int panjang, int lebar, int tinggi) {
        return panjang >= MIN_DIMENSI_CM && panjang <= MAX_DIMENSI_CM &&
               lebar >= MIN_DIMENSI_CM && lebar <= MAX_DIMENSI_CM &&
               tinggi >= MIN_DIMENSI_CM && tinggi <= MAX_DIMENSI_CM;
    }

    /**
     * Validasi berat parsel
     */
    public static boolean validasiBerat(int beratGram) {
        return beratGram >= MIN_BERAT_GRAM && beratGram <= MAX_BERAT_GRAM;
    }

    /**
     * Validasi jenis barang
     */
    public static boolean validasiJenisBarang(String jenisBarang) {
        if (jenisBarang == null || jenisBarang.trim().isEmpty()) {
            return false;
        }
        return jenisBarang.trim().length() >= 2 && jenisBarang.trim().length() <= 50;
    }

    /**
     * Hitung volume parsel dalam cm3
     */
    public static double hitungVolume(Parsel parsel) {
        if (parsel == null) return 0;
        return (double) parsel.getPanjangCm() * parsel.getLebarCm() * parsel.getTinggiCm();
    }

    /**
     * Hitung volume dalam liter
     */
    public static double hitungVolumeLiter(Parsel parsel) {
        return hitungVolume(parsel) / 1000.0; 
    }

    /**
     * Hitung berat dalam kilogram
     */
    public static double hitungBeratKg(Parsel parsel) {
        if (parsel == null) return 0;
        return parsel.getBeratGram() / 1000.0;
    }

    /**
     * Format informasi untuk parsel
     */
    public static String formatInfoLengkap(Parsel parsel) {
        if (parsel == null) return "Parsel tidak valid";
        
        return String.format(
            "ID: %s\n" +
            "Dimensi: %s\n" +
            "Volume: %.2f cm3 (%.3f L)\n" +
            "Berat: %d gram (%.3f kg)\n" +
            "Jenis: %s\n" +
            "Status: %s",
            parsel.getId(),
            parsel.getDimensiFormatted(),
            hitungVolume(parsel),
            hitungVolumeLiter(parsel),
            parsel.getBeratGram(),
            hitungBeratKg(parsel),
            parsel.getJenisBarang(),
            ParselStatusHelper.getStatusDisplay(parsel.getStatus())
        );
    }

    /**
     * Cari parsel berdasarkan kriteria
     */
    public static List<Parsel> cariParsel(List<Parsel> daftarParsel, String kataCari) {
        if (daftarParsel == null || kataCari == null) {
            return daftarParsel;
        }
        
        String cari = kataCari.toLowerCase().trim();
        if (cari.isEmpty()) {
            return daftarParsel;
        }
        
        return daftarParsel.stream()
            .filter(parsel -> 
                parsel.getId().toLowerCase().contains(cari) ||
                parsel.getJenisBarang().toLowerCase().contains(cari) ||
                parsel.getDimensiFormatted().toLowerCase().contains(cari) ||
                ParselStatusHelper.getStatusDisplay(parsel.getStatus()).toLowerCase().contains(cari)
            )
            .collect(Collectors.toList());
    }

    /**
     * Filter parsel berdasarkan status
     */
    public static List<Parsel> filterByStatus(List<Parsel> daftarParsel, String status) {
        if (daftarParsel == null || status == null || "Semua Status".equals(status)) {
            return daftarParsel;
        }
        
        return daftarParsel.stream()
            .filter(parsel -> status.equals(ParselStatusHelper.getStatusDisplay(parsel.getStatus())))
            .collect(Collectors.toList());
    }

    /**
     * Filter parsel berdasarkan jenis barang
     */
    public static List<Parsel> filterByJenisBarang(List<Parsel> daftarParsel, String jenisBarang) {
        if (daftarParsel == null || jenisBarang == null || "Semua Jenis".equals(jenisBarang)) {
            return daftarParsel;
        }
        
        return daftarParsel.stream()
            .filter(parsel -> jenisBarang.equals(parsel.getJenisBarang()))
            .collect(Collectors.toList());
    }

    public static String generateIdParsel(List<Parsel> existingParsels) {
        int counter = 1;
        if (existingParsels != null) {
            counter = existingParsels.size() + 1;
        }

        while (true) {
            String baseId = String.format("P%03d", counter);
            boolean exists = false;
            if (existingParsels != null) {
                for (Parsel p : existingParsels) {
                    if (baseId.equals(p.getId())) {
                        exists = true;
                        break;
                    }
                }
            }
            if (!exists) {
                return baseId;
            }
            counter++;
        }
    }

    public static class ValidasiResult {
        private boolean valid;
        private String pesanError;
        
        public ValidasiResult(boolean valid, String pesanError) {
            this.valid = valid;
            this.pesanError = pesanError;
        }
        
        public boolean isValid() { return valid; }
        public String getPesanError() { return pesanError; }
    }

    /**
     * Validasi lengkap parsel
     */
    public static ValidasiResult validasiLengkap(String id, int panjang, int lebar, 
                                               int tinggi, int berat, String jenisBarang) {
        // Validasi ID
        if (!validasiIdParsel(id)) {
            return new ValidasiResult(false, "ID Parsel tidak valid (minimal 3 karakter, hanya huruf, angka, - dan _)");
        }
        
        // Validasi dimensi
        if (!validasiDimensi(panjang, lebar, tinggi)) {
            return new ValidasiResult(false, 
                String.format("Dimensi tidak valid (harus antara %d-%d cm)", MIN_DIMENSI_CM, MAX_DIMENSI_CM));
        }
        
        // Validasi berat
        if (!validasiBerat(berat)) {
            return new ValidasiResult(false, 
                String.format("Berat tidak valid (harus antara %d-%d gram)", MIN_BERAT_GRAM, MAX_BERAT_GRAM));
        }
        
        // Validasi jenis barang
        if (!validasiJenisBarang(jenisBarang)) {
            return new ValidasiResult(false, "Jenis barang tidak valid (2-50 karakter)");
        }
        
        return new ValidasiResult(true, "");
    }

    public static String formatStatus(String status) {
        return ParselStatusHelper.getStatusDisplay(status);
    }

    public static String getStatusCssClass(String status) {
        if (status == null) return "";
        
        switch (status.toLowerCase()) {
            case "not_registered":
                return "status-default";
            case "registered":
                return "status-registered";
            case "in_shipment":
                return "status-in-shipment";
            case "delivered":
                return "status-delivered";
            default:
                return "";
        }
    }

    /**
     * Cek apakah parsel bisa dihapus (hanya jika status tidak terdaftar)
     */
    public static boolean bisaDihapus(Parsel parsel) {
        return ParselStatusHelper.bisaDihapus(parsel.getStatus());
    }

    /**
     * Cek apakah parsel bisa diedit (hanya jika status tidak terdaftar)
     */
    public static boolean bisaDiedit(Parsel parsel) {
        return ParselStatusHelper.bisaDiedit(parsel.getStatus());
    }

    public static String[] getJenisBarangUmum() {
        return new String[]{
            "Elektronik",
            "Pakaian", 
            "Makanan",
            "Buku",
            "Dokumen",
            "Peralatan",
            "Mainan",
            "Kosmetik",
            "Obat-obatan",
            "Aksesoris",
            "Lainnya"
        };
    }

    /**
     * Hitung estimasi biaya pengiriman berdasarkan berat dan volume
     */
    public static double estimasiBiayaPengiriman(Parsel parsel, boolean domestik) {
        if (parsel == null) return 0;
        
        double biayaBase = domestik ? 10000 : 25000;
        double biayaBerat = parsel.getBeratGram() * (domestik ? 2 : 5); 
        double biayaVolume = hitungVolume(parsel) * (domestik ? 0.1 : 0.3); 
        
        return biayaBase + biayaBerat + biayaVolume;
    }

    /**
     * Format biaya dalam Rupiah
     */
    public static String formatBiaya(double biaya) {
        return String.format("Rp %.0f", biaya);
    }

    public static boolean tampilkanKonfirmasi(String judul, String header, String konten) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(konten);
        
        alert.getDialogPane().getStylesheets().add(
            ParselUtils.class.getResource("/css/parsel-styles.css").toExternalForm()
        );
        
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /**
     * Tampilkan informasi dialog
     */
    public static void tampilkanInfo(String judul, String konten) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(konten);
        
        alert.getDialogPane().getStylesheets().add(
            ParselUtils.class.getResource("/css/parsel-styles.css").toExternalForm()
        );
        
        alert.showAndWait();
    }

    /**
     * Tampilkan error dialog
     */
    public static void tampilkanError(String judul, String konten) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(judul);
        alert.setHeaderText("Terjadi Kesalahan");
        alert.setContentText(konten);
        
        alert.getDialogPane().getStylesheets().add(
            ParselUtils.class.getResource("/css/parsel-styles.css").toExternalForm()
        );
        
        alert.showAndWait();
    }

    public static String sanitizeInput(String input) {
        if (input == null) return "";
        return input.trim().replaceAll("[<>\"'&]", "");
    }

    /**
     * Statistics untuk parsel
     */
    public static class ParselStatistics {
        private int totalParsel;
        private int parselTidakTerdaftar;
        private int parselTerdaftar;
        private double totalBerat;
        private double totalVolume;
        
        public ParselStatistics(List<Parsel> daftarParsel) {
            if (daftarParsel == null) {
                return;
            }
            
            this.totalParsel = daftarParsel.size();
            this.parselTidakTerdaftar = (int) daftarParsel.stream()
                .filter(p -> ParselStatusHelper.STATUS_NOT_REGISTERED.equals(p.getStatus()) || "unregistered".equals(p.getStatus()))
                .count();
            this.parselTerdaftar = (int) daftarParsel.stream()
                .filter(p -> ParselStatusHelper.STATUS_REGISTERED.equals(p.getStatus()))
                .count();
            this.totalBerat = daftarParsel.stream()
                .mapToDouble(p -> p.getBeratGram()).sum();
            this.totalVolume = daftarParsel.stream()
                .mapToDouble(ParselUtils::hitungVolume).sum();
        }
        
        public int getTotalParsel() { return totalParsel; }
        public int getParselTidakTerdaftar() { return parselTidakTerdaftar; }
        public int getParselTerdaftar() { return parselTerdaftar; }
        public double getTotalBerat() { return totalBerat; }
        public double getTotalVolume() { return totalVolume; }
        
        public String getSummary() {
            return String.format(
                "Total Parsel: %d\n" +
                "Belum Terdaftar: %d | Terdaftar: %d\n" +
                "Total Berat: %.2f kg\n" +
                "Total Volume: %.2f L",
                totalParsel, parselTidakTerdaftar, parselTerdaftar,
                totalBerat / 1000.0, totalVolume / 1000.0
            );
        }
    }

    public static String generateLaporanParsel(List<Parsel> daftarParsel) {
        if (daftarParsel == null || daftarParsel.isEmpty()) {
            return "Tidak ada data parsel.";
        }
        
        StringBuilder laporan = new StringBuilder();
        laporan.append("=== LAPORAN MANAJEMEN PARSEL O.W.C.A ===\n\n");
        
        ParselStatistics stats = new ParselStatistics(daftarParsel);
        laporan.append("RINGKASAN:\n");
        laporan.append(stats.getSummary()).append("\n\n");
        
        laporan.append("DETAIL PARSEL:\n");
        laporan.append(String.format("%-8s %-15s %-10s %-15s %-12s\n", 
            "ID", "Dimensi", "Berat(g)", "Jenis", "Status"));
        laporan.append("-".repeat(70)).append("\n");
        
        for (Parsel parsel : daftarParsel) {
            laporan.append(String.format("%-8s %-15s %-10d %-15s %-12s\n",
                parsel.getId(),
                parsel.getDimensiFormatted(),
                parsel.getBeratGram(),
                parsel.getJenisBarang().length() > 15 ? 
                    parsel.getJenisBarang().substring(0, 12) + "..." : parsel.getJenisBarang(),
                ParselStatusHelper.getStatusDisplay(parsel.getStatus())
            ));
        }
        
        return laporan.toString();
    }
}