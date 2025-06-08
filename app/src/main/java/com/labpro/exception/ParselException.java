package com.labpro.exception;

public class ParselException extends Exception {
    
    private final String kodeError;
    private final String aksi;

    public ParselException(String pesan) {
        super(pesan);
        this.kodeError = "PARSEL_ERROR";
        this.aksi = "UNKNOWN";
    }

    public ParselException(String pesan, String kodeError) {
        super(pesan);
        this.kodeError = kodeError;
        this.aksi = "UNKNOWN";
    }

    public ParselException(String pesan, String kodeError, String aksi) {
        super(pesan);
        this.kodeError = kodeError;
        this.aksi = aksi;
    }

    public ParselException(String pesan, Throwable cause) {
        super(pesan, cause);
        this.kodeError = "PARSEL_ERROR";
        this.aksi = "UNKNOWN";
    }

    public ParselException(String pesan, String kodeError, String aksi, Throwable cause) {
        super(pesan, cause);
        this.kodeError = kodeError;
        this.aksi = aksi;
    }

    public String getKodeError() {
        return kodeError;
    }

    public String getAksi() {
        return aksi;
    }

    public String getDetailError() {
        return String.format("[%s] %s - Aksi: %s", kodeError, getMessage(), aksi);
    }

    /**
     * Exception ID Parsel tidak boleh duplikat
     */
    public static class ParselSudahAdaException extends ParselException {
        public ParselSudahAdaException(String idParsel) {
            super("Parsel dengan ID '" + idParsel + "' sudah terdaftar dalam sistem", 
                  "DUPLICATE_ID", "CREATE");
        }
    }

    /**
     * Exception jika Parsel IDnya ga ditemukan
     */
    public static class ParselTidakDitemukanException extends ParselException {
        public ParselTidakDitemukanException(String idParsel) {
            super("Parsel dengan ID '" + idParsel + "' tidak ditemukan dalam sistem", 
                  "NOT_FOUND", "READ");
        }
    }

    /**
     * Exception untuk validasi input Parsel
     */
    public static class ParselValidasiException extends ParselException {
        public ParselValidasiException(String pesanValidasi) {
            super("Validasi parsel gagal: " + pesanValidasi, 
                  "VALIDATION_ERROR", "VALIDATE");
        }
    }

    /**
     * Exception untuk operasi yang tidak diizinkan
     */
    public static class ParselStatusException extends ParselException {
        public ParselStatusException(String idParsel, String status, String operasi) {
            super(String.format("Operasi '%s' tidak dapat dilakukan pada parsel '%s' dengan status '%s'", 
                               operasi, idParsel, status), 
                  "INVALID_STATUS", operasi.toUpperCase());
        }
    }

    /**
     * Exception untuk operasi delete yang gagal
     */
    public static class ParselDeleteException extends ParselException {
        public ParselDeleteException(String idParsel, String alasan) {
            super("Tidak dapat menghapus parsel '" + idParsel + "': " + alasan, 
                  "DELETE_FAILED", "DELETE");
        }
    }

    /**
     * Exception untuk operasi repository yang gagal
     */
    public static class ParselRepositoryException extends ParselException {
        public ParselRepositoryException(String operasi, Throwable cause) {
            super("Operasi repository gagal: " + operasi, 
                  "REPOSITORY_ERROR", operasi, cause);
        }
    }
}