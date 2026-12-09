package com.genuinebank.common.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        Field secretField = JwtUtil.class.getDeclaredField("secret");
        secretField.setAccessible(true);
        secretField.set(jwtUtil, "my-secret-key-my-secret-key-my-secret-key");
        Field expField = JwtUtil.class.getDeclaredField("expirationMs");
        expField.setAccessible(true);
        expField.set(jwtUtil, 86400000L);
    }

    @Test
    void generateToken_containsUsernameAndRole() {
        String token = jwtUtil.generateToken("john", "CUSTOMER");
        assertNotNull(token);
        assertEquals("john", jwtUtil.extractUsername(token));
        assertEquals("CUSTOMER", jwtUtil.extractRole(token));
    }

    @Test
    void isTokenValid_validToken_returnsTrue() {
        String token = jwtUtil.generateToken("john", "CUSTOMER");
        assertTrue(jwtUtil.isTokenValid(token, "john"));
    }

    @Test
    void isTokenValid_wrongUsername_returnsFalse() {
        String token = jwtUtil.generateToken("john", "CUSTOMER");
        assertFalse(jwtUtil.isTokenValid(token, "jane"));
    }

    @Test
    void extractExpiration_futureDate() {
        String token = jwtUtil.generateToken("john", "CUSTOMER");
        assertTrue(jwtUtil.extractExpiration(token).after(new java.util.Date()));
    }

    @Test
    void generateToken_adminRole_extractedCorrectly() {
        String token = jwtUtil.generateToken("admin", "ADMIN");
        assertEquals("ADMIN", jwtUtil.extractRole(token));
    }
}