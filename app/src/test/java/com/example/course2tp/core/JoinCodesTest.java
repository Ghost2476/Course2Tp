package com.example.course2tp.core;

import static org.junit.Assert.*;
import org.junit.Test;

public class JoinCodesTest {
    @Test public void generatesSixAllowedCharacters() {
        for (int i = 0; i < 200; i++) {
            String code = JoinCodes.generate();
            assertEquals(6, code.length());
            assertTrue(code.matches("[A-HJ-NP-Z2-9]{6}"));
        }
    }
    @Test public void normalizeTrimsAndUppercases() {
        assertEquals("AB3XYZ", JoinCodes.normalize("  ab3xyz "));
        assertEquals("", JoinCodes.normalize(null));
    }
}