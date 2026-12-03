package com.example.course2tp.importer;

import static org.junit.Assert.assertEquals;
import org.junit.Test;

public class AnswerCheckerTest {
    @Test public void fullOverlapIsCorrect() {
        AnswerChecker.Result r = AnswerChecker.check(
                "class Circle with constructor and perimeter",
                "Circle class constructor perimeter", false);
        assertEquals(AnswerChecker.CORRECT, r.verdict);
    }

    @Test public void emptyAnswerIsWrong() {
        assertEquals(AnswerChecker.WRONG,
                AnswerChecker.check("", "Circle class", false).verdict);
    }

    @Test public void selfCheckIsUnverified() {
        assertEquals(AnswerChecker.UNVERIFIED,
                AnswerChecker.check("x", "Circle class", true).verdict);
    }
}