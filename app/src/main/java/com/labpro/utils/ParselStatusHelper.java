package com.labpro.utils;

public class ParselStatusHelper {

    // Constraints untuk status
    public static final String STATUS_UNREGISTERED = "Unregistered"; // Unregistered
    public static final String STATUS_REGISTERED = "Registered";         // Registered

    public static String getStatusDisplay(String status) {
        if (status == null) return "Tidak Diketahui";
        switch (status.toLowerCase()) {
            case "unregistered":
                return "Unregistered";
            case "registered":
                return "Registered";
            default:
                return status;
        }
    }

    /**
     * Cek apakah parsel bisa diedit (hanya berlaku jika status parsel belum terdaftar)
     */
   public static boolean bisaDiedit(String status) {
        return STATUS_UNREGISTERED.equalsIgnoreCase(status)
            || "Unregistered".equalsIgnoreCase(status);
    }
    
    public static boolean bisaDihapus(String status) {
        return STATUS_UNREGISTERED.equalsIgnoreCase(status)
            || "Unregistered".equalsIgnoreCase(status);
    }

    /**
     * Get semua status untuk filtering
     */
    public static String[] getAllStatusForFilter() {
        return new String[]{
            "Semua Status",
            getStatusDisplay(STATUS_UNREGISTERED),
            getStatusDisplay(STATUS_REGISTERED)
        };
    }

    public static String getStatusCode(String displayStatus) {
        switch (displayStatus) {
            case "Unregistered":
                return STATUS_UNREGISTERED;
            case "Registered":
                return STATUS_REGISTERED;
            default:
                return displayStatus;
        }
    }
}