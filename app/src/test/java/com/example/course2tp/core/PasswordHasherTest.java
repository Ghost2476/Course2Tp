package com.example.course2tp.core;

import static org.junit.Assert.*;
import org.junit.Test;

public class PasswordHasherTest {
    @Test public void sameInputSameHash() {
        String salt = PasswordHasher.newSalt();
        assertEquals(PasswordHasher.hash("secret1", salt), PasswordHasher.hash("secret1", salt));
    }
    @Test public void differentSaltDifferentHash() {
        assertNotEquals(PasswordHasher.hash("secret1", PasswordHasher.newSalt()),
                PasswordHasher.hash("secret1", PasswordHasher.newSalt()));
    }
    @Test public void matchesChecksPassword() {
        String salt = PasswordHasher.newSalt();
        String h = PasswordHasher.hash("secret1", salt);
        assertTrue(PasswordHasher.matches("secret1", salt, h));
        assertFalse(PasswordHasher.matches("secret2", salt, h));
    }
}