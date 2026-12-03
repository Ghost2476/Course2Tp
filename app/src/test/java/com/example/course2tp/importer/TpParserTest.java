package com.example.course2tp.importer;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class TpParserTest {

    static List<TextLines.Line> lines(String... texts) {
        List<TextLines.Line> out = new ArrayList<>();
        for (String t : texts) out.add(new TextLines.Line(1, t));
        return out;
    }

    @Test public void splitsExercisesAndSubQuestions() {
        List<TpParser.Ex> list = TpParser.parse(lines(
                        "2.1 Basic Exercises", "Exercise 1: Multiples", "Write a script:",
                        "a) Using LOOP", "b) Using WHILE", "Exercise 2: Sequence", "Use FOR.",
                        "2.2 Intermediate Exercises", "Exercise 3 - Sum", "Add numbers."),
                DocPatterns.exerciseHeader(""), DocPatterns.SUB_QUESTION);
        assertEquals(3, list.size());
        assertEquals(2, list.get(0).questions.size());
        assertEquals("a", list.get(0).questions.get(0).label);
        assertEquals("Using WHILE", list.get(0).questions.get(1).text);
        assertEquals(1, list.get(1).questions.size());
        assertEquals("Sum", list.get(2).title);
    }

    @Test public void acceptsNumberPrefixAndFrenchWord() {
        List<TpParser.Ex> list = TpParser.parse(lines(
                        "1.1 Exercice 4 : Automate fini", "Construire un automate."),
                DocPatterns.exerciseHeader(""), DocPatterns.SUB_QUESTION);
        assertEquals(1, list.size());
        assertEquals(4, list.get(0).number);
        assertEquals("Automate fini", list.get(0).title);
    }

    @Test public void sectionHeadingEndsExercise() {
        List<TpParser.Ex> list = TpParser.parse(lines(
                        "Exercise 9: Inventory", "Write a block.",
                        "4 Appendix: Useful functions", "MOD(n, m) : remainder"),
                DocPatterns.exerciseHeader(""), DocPatterns.SUB_QUESTION);
        assertEquals("Write a block.", list.get(0).statement);
    }

    @Test public void customKeywordIsAccepted() {
        List<TpParser.Ex> list = TpParser.parse(lines("Question 2 : Donner la regex"),
                DocPatterns.exerciseHeader("Question"), DocPatterns.SUB_QUESTION);
        assertEquals(1, list.size());
        assertEquals(2, list.get(0).number);
    }

    @Test public void readsSolutionMarkers() {
        List<TpParser.Ex> list = TpParser.parse(lines(
                        "Exercise 1: Multiples", "Problem: x", "Solution a) With LOOP", "code a",
                        "Solution b) With WHILE", "code b"),
                DocPatterns.exerciseHeader(""), DocPatterns.SUB_SOLUTION);
        assertEquals(2, list.get(0).questions.size());
        assertEquals("With LOOP\ncode a", list.get(0).questions.get(0).text);
        assertEquals("b", list.get(0).questions.get(1).label);
    }
    @Test public void reflowJoinsWrappedLinesAndKeepsBullets() {
        String out = Reflow.apply("Write a class:\n\u2022 as private data of the origin\n"
                        + "of the circle\n\u2022 a public constructor,\nWrite a main.",
                DocPatterns.SUB_QUESTION);
        assertEquals("Write a class:\n\u2022 as private data of the origin of the circle\n"
                + "\u2022 a public constructor,\nWrite a main.", out);
    }

    @Test public void reflowDoesNotJoinSubQuestions() {
        String text = "a -with offline member functions,\nb- with online member functions.";
        assertEquals(text, Reflow.apply(text, DocPatterns.SUB_QUESTION));
    }

    @Test public void reflowKeepsCodeLines() {
        String text = "-- Insert test data\nINSERT INTO T VALUES (1);";
        assertEquals(text, Reflow.apply(text, DocPatterns.SUB_QUESTION));
    }
}