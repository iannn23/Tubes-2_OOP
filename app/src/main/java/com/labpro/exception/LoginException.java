package com.labpro.exception;

public class LoginException extends Exception {
    public LoginException(String message) {
        super(message); // Kirim pesan ke constructor kelas parent (Exception)
    }
}
