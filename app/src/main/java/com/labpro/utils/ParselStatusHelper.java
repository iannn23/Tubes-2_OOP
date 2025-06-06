package com.labpro.utils;

public class ParselStatusHelper {
    
    // Status constants 
    public static final String STATUS_REGISTERED = "registered";
    public static final String STATUS_IN_SHIPMENT = "in_shipment";
    public static final String STATUS_DELIVERED = "delivered";
    
    public static String getStatusDisplay(String status) {
        if (status == null) return "Tidak Diketahui";
        
        switch (status.toLowerCase()) {
            case STATUS_REGISTERED:
                return "Terdaftar";
            case STATUS_IN_SHIPMENT:
                return "Dalam Pengiriman";
            case STATUS_DELIVERED:
                return "Terkirim";
            default:
                return status;
        }
    }
    
    /**
     * Cek apakah parsel bisa diedit 
     */
    public static boolean bisaDiedit(String status) {
        return !STATUS_REGISTERED.equals(status);
    }
    
    /**
     * Cek apakah parsel bisa dihapus 
     */
    public static boolean bisaDihapus(String status) {
        return STATUS_REGISTERED.equals(status);
    }
    
    /**
     * Cek apakah parsel bisa dipilih untuk pengiriman
     */
    public static boolean bisaDipilihUntukPengiriman(String status) {
        return STATUS_REGISTERED.equals(status);
    }
    
    /**
     * Update status parsel ke dalam pengiriman
     */
    public static String updateStatusKedalamPengiriman() {
        return STATUS_IN_SHIPMENT;
    }
    
    /**
     * Update status parsel ke terkirim
     */
    public static String updateStatusTerkirim() {
        return STATUS_DELIVERED;
    }
    
    /**
     * Get semua status yang tersedia untuk filter
     */
    public static String[] getAllStatusForFilter() {
        return new String[]{
            "Semua Status",
            getStatusDisplay(STATUS_REGISTERED),
            getStatusDisplay(STATUS_IN_SHIPMENT),
            getStatusDisplay(STATUS_DELIVERED)
        };
    }
    
    /**
     * Convert status display kembali ke status code
     */
    public static String getStatusCode(String displayStatus) {
        switch (displayStatus) {
            case "Terdaftar":
                return STATUS_REGISTERED;
            case "Dalam Pengiriman":
                return STATUS_IN_SHIPMENT;
            case "Terkirim":
                return STATUS_DELIVERED;
            default:
                return displayStatus;
        }
    }
}