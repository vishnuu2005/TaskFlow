package com.taskflow.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;

class SecurityConfigTest {

    @Test
    void bcryptPasswordEncoder_HashesAndVerifiesPasswords() {
        PasswordEncoder encoder = new BCryptPasswordEncoder();
        String hash = encoder.encode("MySecretPass123!");
        assertNotEquals("MySecretPass123!", hash);
        assertTrue(encoder.matches("MySecretPass123!", hash));
        assertFalse(encoder.matches("WrongPass", hash));
    }
}
