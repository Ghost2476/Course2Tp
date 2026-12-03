package com.example.course2tp.importer;

import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class TextLinesTest {

    private static String texts(List<TextLines.Line> lines) {
        StringBuilder sb = new StringBuilder();
        for (TextLines.Line l : lines) sb.append(l.text).append('|');
        return sb.toString();
    }

    @Test public void removesRunningHeaderAndPageNumbers() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList(
                "Course Header Sousse Advanced\nExercise 1: A\nText one\n1",
                "Course Header Sousse Advanced\nMore text\n2"), false);
        assertEquals("Exercise 1: A|Text one|More text|", texts(out));
    }

    @Test public void ignoresTableOfContentsLines() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList(
                "1.1 Exercise 1: Multiples . . . . . . . . . . 3\nReal line"), false);
        assertEquals("Real line|", texts(out));
    }

    @Test public void stripsOnlySequentialCodeNumbers() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList(
                "1 SET X ON;\n2\n3 DECLARE\n30 is a multiple of 3"), true);
        assertEquals("SET X ON;|DECLARE|30 is a multiple of 3|", texts(out));
    }

    @Test public void keepsRealTrailingDigitWhenPageNumberExists() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList(
                "Running header of the document X\nSome text 5\n7",
                "Running header of the document X\nNext"), false);
        assertEquals("Some text 5|Next|", texts(out));
    }

    @Test public void removesGluedPageNumber() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList(
                "Running header of the document X\nSome text 5",
                "Running header of the document X\nNext"), false);
        assertEquals("Some text|Next|", texts(out));
    }
    @Test public void bulletGlyphBecomesBullet() {
        List<TextLines.Line> out = TextLines.clean(Arrays.asList("\uF0B7 as private data"), false);
        assertEquals("\u2022 as private data|", texts(out));
    }
}