//package com.labpro;
//import org.junit.jupiter.api.Test;
//import com.labpro.model.Akun;
//import com.labpro.datastore.*;
//
//
//import static org.junit.jupiter.api.Assertions.*;
//
//import org.junit.jupiter.api.BeforeAll;
//
//class AppTest {
//
//    @BeforeAll
//    static void setup() {
//        // (Opsional) Bisa dicek di sini kalau file "akun_test.json" ada di classpath.
//        // Kalau JSONAdapter butuh init specific path, inisialisasi di sini.
//    }
//
//    /**
//     * Test ketika username & password sesuai dengan satu record di akun_test.json.
//     */
//
//    /*
//    1. Test Akun
//     */
//    @Test
//    void validateLogin_withValidCredentials_returnsTrue() {
//        // buat anonymous subclass Akun (hanya untuk memanggil validateLogin)
//        Akun dummy = new Akun("unused-id", "doesnt_matter", "doesnt_matter", false) { };
//
//        boolean result = dummy.validateLogin("admin", "iloveoop");
//        assertTrue(result, "Seharusnya validLogin mengembalikan true kalau data sesuai JSON");
//    }
//
//    /**
//     * Test ketika username ada, tetapi password salah.
//     */
//    @Test
//    void validateLogin_withWrongPassword_returnsFalse() {
//        Akun dummy = new Akun("x", "x", "x", false) { };
//
//        boolean result = dummy.validateLogin("admin", "wrongPassword");
//        assertFalse(result, "Password salah -> seharusnya false");
//    }
//
//    /**
//     * Test ketika username tidak ada di JSON.
//     */
//    @Test
//    void validateLogin_withNonExistentUser_returnsFalse() {
//        Akun dummy = new Akun("x", "x", "x", false) { };
//
//        boolean result = dummy.validateLogin("unknownUser", "somePass");
//        assertFalse(result, "Username tidak ada di JSON -> seharusnya false");
//    }
//
//    /**
//     * (Opsional) Test beberapa akun non‐admin dan admin.
//     */
//    @Test
//    void validateLogin_multipleAccounts() {
//        Akun dummy = new Akun("x","x","x", false) { };
//
//        // admin1 benar
//        assertTrue(dummy.validateLogin("admin","iloveoop"));
//
//        // kurir1 benar
//        assertTrue(dummy.validateLogin("sititit","password"));
//
//        // kurir1 + password salah
//        assertFalse(dummy.validateLogin("sititit","123456"));
//
//        // user random
//        assertFalse(dummy.validateLogin("someUser","anyPass"));
//    }
//}