package com.example.course2tp.importer;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class CourseParserTest {

    @Test public void splitsSectionsAndKeepsText() {
        List<TextLines.Line> lines = new ArrayList<>();
        for (String t : new String[]{"1 Theoretical Concepts", "1.1 Introduction",
                "Some intro text", "1.2.1 IF Statement", "IF syntax", "DECLARE",
                "Chapitre 2 : Automates finis", "Definition"}) {
            lines.add(new TextLines.Line(1, t));
        }
        List<CourseParser.Sec> secs = CourseParser.parse(lines);
        assertEquals(4, secs.size());
        assertEquals("1.1", secs.get(1).number);
        assertEquals("Some intro text", secs.get(1).text);
        assertEquals("IF syntax\nDECLARE", secs.get(2).text);
        assertEquals("2", secs.get(3).number);
        assertEquals("Automates finis", secs.get(3).title);
    }
}