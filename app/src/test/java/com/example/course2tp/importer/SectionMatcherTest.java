package com.example.course2tp.importer;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class SectionMatcherTest {
    private final List<String> titles = Arrays.asList(
            "IF Statement", "CASE Statement", "Basic Loop (LOOP)", "FOR Loop", "WHILE Loop");

    @Test public void picksTheRareTitleWord() {
        assertEquals(4, SectionMatcher.best("Using the WHILE loop", titles));
        assertEquals(3, SectionMatcher.best("Using a FOR statement", titles));
    }

    @Test public void tieMeansNoAnswer() {
        assertEquals(-1, SectionMatcher.best("loop", titles));
    }

    @Test public void noSharedWordMeansNoAnswer() {
        assertEquals(-1, SectionMatcher.best("Bulk insert of numbers", titles));
    }

    @Test public void ignoresAccentsAndCase() {
        assertEquals(0, SectionMatcher.best("Définition des AUTOMATES",
                Arrays.asList("Définition d'un automate", "Langages réguliers")));
    }
}