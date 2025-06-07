package com.labpro.utils;

public class ParselStatusHelper {

    // Constraints untuk status
    public static final String STATUS_NOT_REGISTERED = "not_registered"; // Belum Terdaftar
    public static final String STATUS_REGISTERED = "registered";         // Terdaftar

    public static String getStatusDisplay(String status) {
        if (status == null) return "Tidak Diketahui";
        switch (status.toLowerCase()) {
            case STATUS_NOT_REGISTERED:
                return "Belum Terdaftar";
            case STATUS_REGISTERED:
                return "Terdaftar";
            default:
                return status;
        }
    }

    /**
     * Cek apakah parsel bisa diedit (hanya berlaku jika status parsel belum terdaftar)
     */
   public static boolean bisaDiedit(String status) {
        return STATUS_NOT_REGISTERED.equalsIgnoreCase(status)
            || "Belum Terdaftar".equalsIgnoreCase(status);
    }
    
    public static boolean bisaDihapus(String status) {
        return STATUS_NOT_REGISTERED.equalsIgnoreCase(status)
            || "Belum Terdaftar".equalsIgnoreCase(status);
    }

    /**
     * Get semua status untuk filtering
     */
    public static String[] getAllStatusForFilter() {
        return new String[]{
            "Semua Status",
            getStatusDisplay(STATUS_NOT_REGISTERED),
            getStatusDisplay(STATUS_REGISTERED)
        };
    }

    public static String getStatusCode(String displayStatus) {
        switch (displayStatus) {
            case "Belum Terdaftar":
                return STATUS_NOT_REGISTERED;
            case "Terdaftar":
                return STATUS_REGISTERED;
            default:
                return displayStatus;
        }
    }
}